-- 기본 데이터: 기준일 기본값과 템플릿
USE bolbbang;
INSERT INTO settings (setting_key, setting_value) VALUES ('GULP_DAYS', '30'), ('RETURN_DAYS', '7');
INSERT INTO promise_templates (kind, title, default_text, sort_order) VALUES
 ('MEAL',  '밥',      '밥 1회 쏜다',   1),
 ('DRINK', '커피·술', '커피 1잔 쏜다', 2),
 ('DO',    '내가 할게', '',            3);
