-- 이미 만들어진 DB(배포 서버)에 나중에 추가한 테이블. 서버가 켜질 때마다 실행해도 안전 (IF NOT EXISTS)
-- 12-11: 로그인 유지 토큰 (재배포·재시작해도 로그인 유지, 파도김 결정)
CREATE TABLE IF NOT EXISTS login_tokens (
  token_hash CHAR(64) PRIMARY KEY,
  member_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expires_at DATETIME NOT NULL,
  INDEX idx_login_tokens_member (member_id),
  FOREIGN KEY (member_id) REFERENCES members(member_id)
);
