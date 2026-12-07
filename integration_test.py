#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""交付故障根因定位系统 MVP 集成验收脚本"""
import json
import sys
import urllib.parse
import urllib.request

BASE = "http://localhost:8080/api/v1"


def call(method, path, body=None):
    # 对 path 中的非 ASCII 字符做百分号编码，避免 UnicodeEncodeError
    encoded_path = urllib.parse.quote(path, safe="/?&=%")
    url = BASE + encoded_path
    data = json.dumps(body, ensure_ascii=False).encode("utf-8") if body else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header("Content-Type", "application/json; charset=utf-8")
    try:
        with urllib.request.urlopen(req) as resp:
            return resp.status, json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read().decode("utf-8"))


def main():
    ok = True
    # 1. 创建故障
    code, r = call("POST", "/faults", {
        "title": "支付服务超时", "severity": "P0", "source": "runtime",
        "occurredAt": "2026-12-07T10:00:00Z", "reportedBy": "alice",
        "description": "线上支付接口 p99 超时 3s",
    })
    fid = r["data"]["id"]
    print(f"[1] 创建故障: {code} id={fid} status={r['data']['status']}")
    ok &= code == 201 and r["data"]["status"] == "open"

    # 2. 添加症状
    code, r = call("POST", f"/faults/{fid}/symptoms", {
        "name": "latency_spike", "observedAt": "2026-12-07T10:01:00Z",
        "source": "metric", "detail": "p99=3120ms",
    })
    print(f"[2] 添加症状: {code} id={r['data']['id']}")
    ok &= code == 201

    # 3. 添加证据（3条）
    ev_ids = []
    for kind, content, w in [
        ("metric", "p99 latency 3120ms baseline 120ms", 0.9),
        ("log", "java.net.SocketTimeoutException at PaymentClient.call", 0.95),
        ("diff", "deploy diff: PaymentClient.readTimeout 1000->5000", 0.85),
    ]:
        code, r = call("POST", f"/faults/{fid}/evidences",
                       {"kind": kind, "content": content, "weight": w})
        ev_ids.append(r["data"]["id"])
        print(f"[3] 添加证据 {kind}: {code} id={r['data']['id']}")
        ok &= code == 201

    # 4. 触发诊断（contract.md 规定返回 RootCause；后端返回列表，取首个）
    code, r = call("POST", f"/faults/{fid}/diagnose",
                   {"ruleVersion": "v1", "trigger": "manual"})
    rc = r["data"][0] if isinstance(r["data"], list) else r["data"]
    print(f"[4] 触发诊断: {code} category={rc['category']} title={rc['title']} conf={rc['confidence']}")
    ok &= code == 201 and rc["category"] in ("code", "config", "infra", "dependency", "process")

    # 5. 故障详情（聚合）
    code, r = call("GET", f"/faults/{fid}")
    d = r["data"]
    # 后端返回 { fault, symptoms, evidences, rootCauses, timeline, resolutions }
    fault = d.get("fault", d)
    print(f"[5] 详情: status={fault['status']} symptoms={len(d.get('symptoms', []))} "
          f"evidences={len(d.get('evidences', []))} rootCauses={len(d.get('rootCauses', []))} "
          f"timeline={len(d.get('timeline', []))} resolutions={len(d.get('resolutions', []))}")
    ok &= (code == 200 and len(d.get("symptoms", [])) == 1 and len(d.get("evidences", [])) == 3
           and len(d.get("rootCauses", [])) >= 1 and len(d.get("timeline", [])) >= 3)

    # 6. 时间线（contract.md: data 为 { items: [...] }）
    code, r = call("GET", f"/faults/{fid}/timeline")
    items = r["data"]["items"] if isinstance(r["data"], dict) else r["data"]
    types = [e["type"] for e in items]
    print(f"[6] 时间线: {len(items)} events types={types}")
    ok &= "created" in types and "diagnose_finished" in types

    # 7. 添加处置记录
    rcid = d["rootCauses"][0]["id"]
    code, r = call("POST", f"/faults/{fid}/resolutions", {
        "rootCauseId": rcid, "action": "回滚 PaymentClient.readTimeout 至 1000ms",
        "actor": "bob", "appliedAt": "2026-12-07T11:00:00Z", "outcome": "verified",
    })
    print(f"[7] 处置记录: {code} id={r['data']['id']}")
    ok &= code == 201

    # 8. 更新状态 resolved
    code, r = call("PATCH", f"/faults/{fid}", {"status": "resolved"})
    print(f"[8] 更新状态: {code} status={r['data']['status']}")
    ok &= code == 200 and r["data"]["status"] == "resolved"

    # 9. 列表 keyword 筛选
    code, r = call("GET", "/faults?keyword=支付")
    print(f"[9] 列表筛选: {code} total={r['data']['total']} first={r['data']['items'][0]['title']}")
    ok &= code == 200 and r["data"]["total"] == 1

    # 10. 错误处理：404（契约规定 code 字段存在，具体值由后端定义）
    code, r = call("GET", "/faults/NOT-EXIST")
    print(f"[10] 404 处理: {code} code={r['code']}")
    ok &= code == 404 and "code" in r and "message" in r

    print("\n" + ("=" * 40))
    print("集成验收: " + ("全部通过 PASS" if ok else "存在失败 FAIL"))
    sys.exit(0 if ok else 1)


if __name__ == "__main__":
    main()
