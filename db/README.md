# DB

- 스키마·기본 데이터 원본: `backend/src/main/resources/db/schema.sql`, `seed.sql`
  (서버가 처음 켜질 때 `DbInitListener`가 테이블이 없으면 자동으로 실행합니다. Railway의 빌드 범위가 backend 폴더라 그 안에 둡니다.)
- 제출용 SQL 파일은 마감 전에 MySQL Workbench의 Data Export(Self-Contained File, 스키마 생성 포함)로 따로 만듭니다.
