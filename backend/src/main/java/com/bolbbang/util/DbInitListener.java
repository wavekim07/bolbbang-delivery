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
                out(sce, "DB 초기화: 테이블이 이미 있어 추가분(migrate.sql)만 확인함");
                promoteAdmin(c, sce);
                seedDemo(c, sce);
                return;
            }
            c.setAutoCommit(false);
            try (Statement st = c.createStatement()) {
                for (String sql : statements("/db/schema.sql")) st.execute(sql);
                for (String sql : statements("/db/seed.sql")) st.execute(sql);
                c.commit();
                out(sce, "DB 초기화: 테이블과 기본 데이터를 만들었음");
                c.setAutoCommit(true);
                promoteAdmin(c, sce);
                seedDemo(c, sce);
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (Exception e) {
            out(sce, "DB 초기화 실패 (서버는 계속 실행): " + e.getMessage());
        }
    }

    /**
     * 환경변수 ADMIN_LOGIN_ID 에 적은 아이디(쉼표로 여러 개)를 관리자로 바꿈.
     * 관리자 가입 화면을 따로 두지 않고, 배포 설정(Railway 변수)을 바꿀 수 있는 사람만 관리자를 정하게 함.
     * 아이디는 비밀이 아니라 환경변수에 둬도 됨. 아직 가입 전이면 가입 뒤 서버를 다시 켜면 적용됨
     */
    private static void promoteAdmin(Connection c, ServletContextEvent sce) throws SQLException {
        String v = System.getenv("ADMIN_LOGIN_ID");
        if (v == null || v.isBlank()) return;
        try (java.sql.PreparedStatement ps = c.prepareStatement("UPDATE members SET role = 'ADMIN' WHERE login_id = ?")) {
            for (String id : v.split(",")) {
                if (id.isBlank()) continue;
                ps.setString(1, id.strip());
                if (ps.executeUpdate() > 0) out(sce, "관리자 지정: " + id.strip());
            }
        }
    }

    /** 환경변수 DEMO_PASSWORD 가 있으면 체험 계정 demo 와 기록을 한 번 만듦 (이미 있으면 그대로) */
    private static void seedDemo(Connection c, ServletContextEvent sce) {
        try {
            out(sce, "[체험 계정] " + DemoSeeder.seed(c, System.getenv("DEMO_PASSWORD")));
        } catch (SQLException e) {
            out(sce, "[체험 계정] 만들기 실패 (서버는 계속 실행): " + e.getMessage());
        }
    }

    /** Tomcat 로그 파일과 표준 출력(Railway Deploy Logs) 둘 다에 남김 */
    private static void out(ServletContextEvent sce, String msg) {
        sce.getServletContext().log(msg);
        System.out.println("[bolbbang] " + msg);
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
