package com.faultrc;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DiagnoseFlowTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullFlow_createFault_addSymptom_addEvidence_diagnose_producesRootCause() throws Exception {
        Map<String, Object> faultBody = Map.of(
                "title", "pod crash loop",
                "severity", "P1",
                "source", "runtime",
                "occurredAt", "2026-12-07T10:00:00Z",
                "reportedBy", "bob"
        );
        MvcResult faultResult = mockMvc.perform(post("/faults")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(faultBody)))
                .andExpect(status().isCreated())
                .andReturn();
        String faultId = extractDataId(faultResult, "id");

        Map<String, Object> symptomBody = Map.of(
                "name", "pod_crash_loop",
                "observedAt", "2026-12-07T10:01:00Z",
                "source", "k8s_event"
        );
        mockMvc.perform(post("/faults/" + faultId + "/symptoms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(symptomBody)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.faultId").value(faultId))
                .andExpect(jsonPath("$.data.name").value("pod_crash_loop"));

        Map<String, Object> evidenceBody = Map.of(
                "kind", "metric",
                "content", "pod restart count > 5 in 5m",
                "weight", 0.85
        );
        mockMvc.perform(post("/faults/" + faultId + "/evidences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(evidenceBody)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.kind").value("metric"))
                .andExpect(jsonPath("$.data.weight").value(0.85));

        Map<String, Object> diagnoseBody = Map.of(
                "ruleVersion", "v1",
                "trigger", "manual"
        );
        MvcResult diagnoseResult = mockMvc.perform(post("/faults/" + faultId + "/diagnose")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(diagnoseBody)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.category").value("infra"))
                .andExpect(jsonPath("$.data.title").exists())
                .andExpect(jsonPath("$.data.confidence").value(0.85))
                .andExpect(jsonPath("$.data.faultId").value(faultId))
                .andReturn();

        assertThat(diagnoseResult.getResponse().getContentAsString()).contains("\"category\":\"infra\"");

        mockMvc.perform(get("/faults/" + faultId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fault.status").value("diagnosing"))
                .andExpect(jsonPath("$.data.rootCauses").isArray())
                .andExpect(jsonPath("$.data.rootCauses[0].category").value("infra"))
                .andExpect(jsonPath("$.data.timeline").isArray());

        mockMvc.perform(get("/faults/" + faultId + "/timeline"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items").isArray())
                .andExpect(jsonPath("$.data.items[0].type").value("created"))
                .andExpect(jsonPath("$.data.items[1].type").value("symptom_observed"))
                .andExpect(jsonPath("$.data.items[2].type").value("evidence_added"))
                .andExpect(jsonPath("$.data.items[3].type").value("diagnose_started"))
                .andExpect(jsonPath("$.data.items[4].type").value("diagnose_finished"));
    }

    @Test
    void diagnose_withoutEvidence_returns400() throws Exception {
        Map<String, Object> faultBody = Map.of(
                "title", "无证据故障",
                "severity", "P2",
                "source", "ci",
                "occurredAt", "2026-12-07T10:00:00Z",
                "reportedBy", "carol"
        );
        MvcResult faultResult = mockMvc.perform(post("/faults")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(faultBody)))
                .andExpect(status().isCreated())
                .andReturn();
        String faultId = extractDataId(faultResult, "id");

        Map<String, Object> diagnoseBody = Map.of(
                "ruleVersion", "v1",
                "trigger", "manual"
        );
        mockMvc.perform(post("/faults/" + faultId + "/diagnose")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(diagnoseBody)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("NO_EVIDENCE"));
    }

    @Test
    void diagnose_onNonExistentFault_returns404() throws Exception {
        Map<String, Object> diagnoseBody = Map.of(
                "ruleVersion", "v1",
                "trigger", "manual"
        );
        mockMvc.perform(post("/faults/F-20261207-9999/diagnose")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(diagnoseBody)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("FAULT_NOT_FOUND"));
    }

    @Test
    void addResolution_autoTransitionsFaultToResolved() throws Exception {
        Map<String, Object> faultBody = Map.of(
                "title", "配置错误",
                "severity", "P1",
                "source", "deploy",
                "occurredAt", "2026-12-07T10:00:00Z",
                "reportedBy", "dave"
        );
        MvcResult faultResult = mockMvc.perform(post("/faults")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(faultBody)))
                .andExpect(status().isCreated())
                .andReturn();
        String faultId = extractDataId(faultResult, "id");

        Map<String, Object> evidenceBody = Map.of(
                "kind", "config",
                "content", "env var DB_URL missing",
                "weight", 0.9
        );
        mockMvc.perform(post("/faults/" + faultId + "/evidences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(evidenceBody)))
                .andExpect(status().isCreated());

        Map<String, Object> diagnoseBody = Map.of(
                "ruleVersion", "v1",
                "trigger", "manual"
        );
        MvcResult rcResult = mockMvc.perform(post("/faults/" + faultId + "/diagnose")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(diagnoseBody)))
                .andExpect(status().isCreated())
                .andReturn();
        String rootCauseId = extractDataId(rcResult, "id");

        Map<String, Object> resolutionBody = Map.of(
                "rootCauseId", rootCauseId,
                "action", "rollback config",
                "actor", "eve",
                "appliedAt", "2026-12-07T11:00:00Z",
                "outcome", "verified"
        );
        mockMvc.perform(post("/faults/" + faultId + "/resolutions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(resolutionBody)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.faultId").value(faultId))
                .andExpect(jsonPath("$.data.rootCauseId").value(rootCauseId));

        mockMvc.perform(get("/faults/" + faultId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fault.status").value("resolved"))
                .andExpect(jsonPath("$.data.resolutions").isArray())
                .andExpect(jsonPath("$.data.resolutions[0].action").value("rollback config"));
    }

    @Test
    void updateClosedFault_returns409() throws Exception {
        Map<String, Object> faultBody = Map.of(
                "title", "已关闭故障",
                "severity", "P3",
                "source", "user_report",
                "occurredAt", "2026-12-07T10:00:00Z",
                "reportedBy", "alice"
        );
        MvcResult faultResult = mockMvc.perform(post("/faults")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(faultBody)))
                .andExpect(status().isCreated())
                .andReturn();
        String faultId = extractDataId(faultResult, "id");

        mockMvc.perform(patch("/faults/" + faultId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "closed"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("closed"));

        mockMvc.perform(patch("/faults/" + faultId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("title", "updated"))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FAULT_CLOSED"));
    }

    private String extractDataId(MvcResult result, String field) throws Exception {
        String content = result.getResponse().getContentAsString();
        JsonNode node = objectMapper.readTree(content);
        return node.get("data").get(field).asText();
    }

    private String extractArrayElementId(MvcResult result, int index, String field) throws Exception {
        String content = result.getResponse().getContentAsString();
        JsonNode node = objectMapper.readTree(content);
        return node.get("data").get(index).get(field).asText();
    }
}
