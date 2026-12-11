# 1단계: Maven으로 war 만들기
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
# 라이브러리 미리 받기(dependency:go-offline)는 Railway에서 플러그인을 못 찾아 실패해서 뺌 (12-11)
RUN mvn -B -ntp package

# 2단계: Tomcat 11에 올려서 실행
FROM tomcat:11.0.30-jre21-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/ROOT.war /usr/local/tomcat/webapps/ROOT.war
ENV TZ=Asia/Seoul
# Railway가 정해 주는 PORT로 Tomcat 포트를 바꾼 뒤 실행 (없으면 8080)
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/\" /usr/local/tomcat/conf/server.xml && catalina.sh run"]
