# 볼빵빵 배달부

"언제 밥 한번 먹자" 같은 가벼운 약속을, 하찮게 생긴 다람쥐가 영수증으로 만들어 배달하고 볼에 챙겨 두는 서비스.
대진대 2026-2 웹프로그래밍·스크립트프로그래밍 기말 프로젝트 (하나의 통합 서비스, 보고서는 과목별).

| 폴더 | 내용 | 배포 |
|---|---|---|
| `frontend/` | React (Vite) 사용자 화면 S1~S9 | Vercel |
| `backend/` | Servlet REST API + JSP (수령 W1·W2, 관리자 W3), Maven, Tomcat 11 | Railway (Dockerfile) |
| `db/` | MySQL 8 스키마 v0.2, 기본 데이터 | Railway MySQL |

## 로컬 실행
1. MySQL에 `db/schema.sql`, `db/seed.sql` 실행
2. 백엔드: 환경변수 `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD` 설정 후 `backend`를 Tomcat 11에 올림 (8080)
3. 프론트: `cd frontend && npm install && npm run dev` (`/api`, `/r`는 8080으로 넘어감)

## 비밀값
DB 비밀번호와 네이버 API 키는 환경변수로만 넣습니다. 이 저장소에는 쓰지 않습니다.
