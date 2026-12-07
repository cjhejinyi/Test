-- 交付故障根因定位系统 MVP 数据库初始化脚本（数据库 fault_rc 需自行创建）
CREATE TABLE IF NOT EXISTS fault (
  id           VARCHAR(64)  NOT NULL PRIMARY KEY,
  title        VARCHAR(255) NOT NULL,
  severity     VARCHAR(8)   NOT NULL,
  status       VARCHAR(16)  NOT NULL DEFAULT 'open',
  source       VARCHAR(32)  NOT NULL,
  occurred_at  DATETIME     NOT NULL,
  reported_by  VARCHAR(64)  NOT NULL,
  description  TEXT,
  created_at   DATETIME     NOT NULL,
  updated_at   DATETIME     NOT NULL,
  deleted      TINYINT      NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS symptom (
  id           VARCHAR(64)  NOT NULL PRIMARY KEY,
  fault_id     VARCHAR(64)  NOT NULL,
  name         VARCHAR(128) NOT NULL,
  observed_at  DATETIME     NOT NULL,
  source       VARCHAR(32)  NOT NULL,
  detail       TEXT,
  created_at   DATETIME     NOT NULL,
  CONSTRAINT fk_symptom_fault FOREIGN KEY (fault_id) REFERENCES fault(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS evidence (
  id           VARCHAR(64)  NOT NULL PRIMARY KEY,
  fault_id     VARCHAR(64)  NOT NULL,
  symptom_id   VARCHAR(64),
  kind         VARCHAR(16)  NOT NULL,
  content      TEXT         NOT NULL,
  weight       DECIMAL(4,3) NOT NULL,
  created_at   DATETIME     NOT NULL,
  CONSTRAINT fk_evidence_fault FOREIGN KEY (fault_id) REFERENCES fault(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS root_cause (
  id              VARCHAR(64)  NOT NULL PRIMARY KEY,
  fault_id        VARCHAR(64)  NOT NULL,
  category        VARCHAR(16)  NOT NULL,
  title           VARCHAR(255) NOT NULL,
  confidence      DECIMAL(4,3) NOT NULL,
  evidence_ids    TEXT         NOT NULL,
  summary         VARCHAR(512) NOT NULL,
  suggested_action TEXT,
  created_at      DATETIME     NOT NULL,
  CONSTRAINT fk_rootcause_fault FOREIGN KEY (fault_id) REFERENCES fault(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS timeline_event (
  id         VARCHAR(64)  NOT NULL PRIMARY KEY,
  fault_id   VARCHAR(64)  NOT NULL,
  type       VARCHAR(32)  NOT NULL,
  actor      VARCHAR(64)  NOT NULL,
  detail     TEXT,
  at         DATETIME     NOT NULL,
  CONSTRAINT fk_timeline_fault FOREIGN KEY (fault_id) REFERENCES fault(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS resolution (
  id           VARCHAR(64)  NOT NULL PRIMARY KEY,
  fault_id     VARCHAR(64)  NOT NULL,
  root_cause_id VARCHAR(64),
  action       TEXT         NOT NULL,
  actor        VARCHAR(64)  NOT NULL,
  applied_at   DATETIME     NOT NULL,
  outcome      VARCHAR(255),
  CONSTRAINT fk_resolution_fault FOREIGN KEY (fault_id) REFERENCES fault(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
