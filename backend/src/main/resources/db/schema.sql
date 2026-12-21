-- 볼빵빵 배달부 스키마 v0.2 (테이블_설계_약속영수증.md 6장과 같음)
CREATE DATABASE IF NOT EXISTS bolbbang DEFAULT CHARACTER SET utf8mb4; USE bolbbang;
CREATE TABLE members (
  member_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  login_id VARCHAR(30) NOT NULL UNIQUE,
  password_hash VARCHAR(100) NOT NULL,
  nickname VARCHAR(20) NOT NULL,
  role ENUM('USER','ADMIN') NOT NULL DEFAULT 'USER',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE promise_templates (
  template_id INT AUTO_INCREMENT PRIMARY KEY,
  kind VARCHAR(20) NOT NULL,
  title VARCHAR(30) NOT NULL,
  default_text VARCHAR(100),
  sort_order INT NOT NULL DEFAULT 0,
  is_active BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE settings (
  setting_key VARCHAR(40) PRIMARY KEY,
  setting_value VARCHAR(100) NOT NULL,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
CREATE TABLE promises (
  promise_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  code CHAR(22) NOT NULL UNIQUE,
  issuer_id BIGINT NOT NULL,
  receiver_id BIGINT NULL,
  receiver_name VARCHAR(20) NOT NULL,
  direction ENUM('GIVE','TAKE') NOT NULL DEFAULT 'GIVE',
  template_id INT NULL,
  content VARCHAR(100) NOT NULL,
  due_date DATE NULL,
  place_note VARCHAR(100) NULL,
  status ENUM('PENDING','CANCELED','GREETING','DECLINED','ACTIVE','DONE','CLOSED','SETTLED') NOT NULL DEFAULT 'PENDING',
  gulp_days INT NOT NULL,
  return_days INT NOT NULL,
  is_hidden BOOLEAN NOT NULL DEFAULT FALSE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  accepted_at DATETIME NULL,
  closed_at DATETIME NULL,
  FOREIGN KEY (issuer_id) REFERENCES members(member_id),
  FOREIGN KEY (receiver_id) REFERENCES members(member_id),
  FOREIGN KEY (template_id) REFERENCES promise_templates(template_id),
  INDEX idx_promises_issuer (issuer_id, status),
  INDEX idx_promises_receiver (receiver_id, status)
);
CREATE TABLE proposals (
  proposal_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  promise_id BIGINT NOT NULL,
  type ENUM('DONE','EXTEND','CLOSE','SETTLE') NOT NULL,
  partner_promise_id BIGINT NULL,
  new_due_date DATE NULL,
  proposer_id BIGINT NULL,
  proposer_name VARCHAR(20) NULL,
  memo VARCHAR(200),
  state ENUM('WAITING','APPROVED','REJECTED','WITHDRAWN') NOT NULL DEFAULT 'WAITING',
  active_flag TINYINT AS (CASE WHEN state='WAITING' THEN 1 ELSE NULL END) STORED,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  decided_at DATETIME NULL,
  FOREIGN KEY (promise_id) REFERENCES promises(promise_id),
  FOREIGN KEY (partner_promise_id) REFERENCES promises(promise_id),
  FOREIGN KEY (proposer_id) REFERENCES members(member_id),
  UNIQUE KEY uq_one_waiting (promise_id, active_flag),
  CONSTRAINT chk_proposer CHECK ((proposer_id IS NULL) <> (proposer_name IS NULL)),
  CONSTRAINT chk_partner CHECK (partner_promise_id IS NULL OR partner_promise_id <> promise_id),
  CONSTRAINT chk_extend_date CHECK (type <> 'EXTEND' OR new_due_date IS NOT NULL)
);
CREATE TABLE promise_events (
  event_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  promise_id BIGINT NOT NULL,
  member_id BIGINT NULL,
  actor_name VARCHAR(20) NULL,
  action VARCHAR(20) NOT NULL,
  proposal_id BIGINT NULL,
  memo VARCHAR(200),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (promise_id) REFERENCES promises(promise_id),
  FOREIGN KEY (member_id) REFERENCES members(member_id),
  FOREIGN KEY (proposal_id) REFERENCES proposals(proposal_id),
  INDEX idx_events_promise (promise_id, created_at),
  CONSTRAINT chk_actor CHECK ((member_id IS NULL) <> (actor_name IS NULL))
);
CREATE TABLE member_promise_views (
  member_id BIGINT NOT NULL,
  promise_id BIGINT NOT NULL,
  view_state ENUM('HIDDEN') NOT NULL DEFAULT 'HIDDEN',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (member_id, promise_id),
  FOREIGN KEY (member_id) REFERENCES members(member_id),
  FOREIGN KEY (promise_id) REFERENCES promises(promise_id)
);
CREATE TABLE reports (
  report_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  promise_id BIGINT NOT NULL,
  reporter_id BIGINT NULL,
  reason VARCHAR(200) NOT NULL,
  state ENUM('OPEN','HIDDEN','DISMISSED') NOT NULL DEFAULT 'OPEN',
  handled_by BIGINT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  handled_at DATETIME NULL,
  FOREIGN KEY (promise_id) REFERENCES promises(promise_id),
  FOREIGN KEY (reporter_id) REFERENCES members(member_id),
  FOREIGN KEY (handled_by) REFERENCES members(member_id)
);

-- 로그인 유지 토큰 (12-11). 쿠키에는 무작위 토큰, DB에는 그 SHA-256 값만 저장
CREATE TABLE login_tokens (
  token_hash CHAR(64) PRIMARY KEY,
  member_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expires_at DATETIME NOT NULL,
  INDEX idx_login_tokens_member (member_id),
  FOREIGN KEY (member_id) REFERENCES members(member_id)
);

-- 알림함 읽은 시각 (12-21). 알림 목록은 promise_events 에서 계산
CREATE TABLE notice_seen (
  member_id BIGINT PRIMARY KEY,
  seen_at DATETIME NOT NULL,
  FOREIGN KEY (member_id) REFERENCES members(member_id)
);
