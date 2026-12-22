# 볼빵빵 배달부

"언제 밥 한번 먹자" 같은 가벼운 약속을, 하찮게 생긴 다람쥐가 영수증으로 만들어 배달하고 볼에 챙겨 두는 서비스.
대진대 2026-2 웹프로그래밍·스크립트프로그래밍 기말 프로젝트 (하나의 통합 서비스, 보고서는 과목별).

| 폴더 | 내용 | 배포 |
|---|---|---|
| `frontend/` | React (Vite) 사용자 화면 S1~S9 | Vercel |
| `backend/` | Servlet REST API + JSP (수령 W1·W2, 관리자 W3), Maven, Tomcat 11 | Railway (Dockerfile) |
| `db/` | DB 안내 (스키마 원본은 `backend/src/main/resources/db/`) | Railway MySQL |

## 로컬 실행
배포 서버(Railway)가 멈춰도 내 컴퓨터에서 같은 서비스를 켤 수 있습니다.

**준비물**: Java 17, Apache Tomcat 11, MySQL 8, Node.js 22 이상 (Eclipse에서 열 때는 Eclipse IDE for Enterprise Java)

1. **DB 만들기**: MySQL에 빈 데이터베이스 하나만 만듭니다. 테이블과 기본 데이터는 서버가 처음 켜질 때 `backend/src/main/resources/db/schema.sql`, `seed.sql`로 자동으로 만듭니다. (제출용 SQL 파일을 직접 불러와도 됩니다.)
   ```sql
   CREATE DATABASE bolbbang CHARACTER SET utf8mb4;
   ```
2. **백엔드 (8080)**: `backend`를 Maven 프로젝트로 열고 Tomcat 11에 올립니다. Eclipse라면 File > Import > Existing Maven Projects로 `backend` 폴더를 열고, Run As > Run on Server로 실행합니다.
   - DB 접속은 환경변수로 넣습니다. 넣지 않으면 기본값 `localhost:3306`, DB `bolbbang`, 계정 `root`, 비밀번호 없음을 씁니다.
     `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE`, `MYSQLUSER`, `MYSQLPASSWORD`
     (Eclipse: Run Configurations > Tomcat > Environment 탭)
   - 선택 환경변수
     - `NAVER_CLIENT_ID`, `NAVER_CLIENT_SECRET`: 네이버 장소 검색 (없으면 "장소는 메모로 적어 주세요"가 나오고 발행은 그대로 됩니다)
     - `ADMIN_LOGIN_ID`: 이 아이디로 가입한 뒤 서버를 다시 켜면 그 회원이 관리자 화면(/admin)을 씁니다
     - `DEMO_PASSWORD`: 넣으면 체험 계정 demo·demo_minsu·demo_jieun을 이 비밀번호로 만듭니다
   - 명령어로 만들 때: `cd backend && mvn package` → `target/ROOT.war`를 Tomcat `webapps`에 넣습니다.
3. **프론트엔드 (5173)**: `cd frontend && npm install && npm run dev` 후 http://localhost:5173 을 엽니다. `/api`, `/r/`, `/admin` 요청은 Vite가 8080 Tomcat으로 넘깁니다.

## 비밀값
DB 비밀번호와 네이버 API 키는 환경변수로만 넣습니다. 이 저장소에는 쓰지 않습니다.
