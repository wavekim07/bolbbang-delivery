package com.bolbbang.util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * 서버가 켜질 때 테이블이 없으면 schema.sql·seed.sql 을 실행해 만든다.
 * 이미 있으면 아무것도 안 함 (데이터를 지우지 않음).
 * DB에 못 붙어도 서버는 계속 켜져 있고 /api/health 에서 db:false 로 보인다.
 */
@WebListener
public class DbInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try (Connection c = Db.get()) {
            if (tableExists(c, "members")) {
                // 이미 있는 DB에는 나중에 추가한 테이블만 만듦 (IF NOT EXISTS라 여러 번 실행해도 안전)
                try (Statement st = c.createStatement()) {
                    for (String sql : statements("/db/migrate.sql")) st.execute(sql);
                }
                sce.getServletContext().log("DB 초기화: 테이블이 이미 있어 추가분(migrate.sql)만 확인함");
                return;
            }
            c.setAutoCommit(false);
            try (Statement st = c.createStatement()) {
                for (String sql : statements("/db/schema.sql")) st.execute(sql);
                for (String sql : statements("/db/seed.sql")) st.execute(sql);
                c.commit();
                sce.getServletContext().log("DB 초기화: 테이블과 기본 데이터를 만들었음");
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (Exception e) {
            sce.getServletContext().log("DB 초기화 실패 (서버는 계속 실행): " + e.getMessage());
        }
    }

    private static boolean tableExists(Connection c, String table) throws SQLException {
        try (ResultSet rs = c.getMetaData().getTables(c.getCatalog(), null, table, new String[] {"TABLE"})) {
            return rs.next();
        }
    }

    /** SQL 파일을 문장 단위로 나눔. 주석, CREATE DATABASE, USE 는 뺌 (DB 이름은 환경변수가 정함) */
    static List<String> statements(String resource) throws IOException {
        try (InputStream in = DbInitListener.class.getResourceAsStream(resource)) {
            if (in == null) throw new IOException(resource + " 없음");
            String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            StringBuilder cleaned = new StringBuilder();
            for (String line : text.split("\\R")) {
                if (!line.trim().startsWith("--")) cleaned.append(line).append('\n');
            }
            List<String> out = new ArrayList<>();
            for (String part : cleaned.toString().split(";")) {
                String s = part.trim();
                if (s.isEmpty()) continue;
                String upper = s.toUpperCase();
                if (upper.startsWith("CREATE DATABASE") || upper.startsWith("USE ")) continue;
                out.add(s);
            }
            return out;
        }
    }
}
