package com.bolbbang.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DB 연결. 주소·계정은 환경변수에서만 읽음 (파일·GitHub에 비밀번호를 쓰지 않음).
 * Railway MySQL이 주는 MYSQLHOST·MYSQLPORT·MYSQLDATABASE·MYSQLUSER·MYSQLPASSWORD 를 그대로 씀.
 * 시간대는 한국 시간으로 고정 (자바 쪽 serverTimezone, DB 세션 time_zone 둘 다).
 */
public final class Db {
    private Db() {}

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL 드라이버가 없음", e);
        }
    }

    private static String env(String key, String fallback) {
        String v = System.getenv(key);
        return (v == null || v.isBlank()) ? fallback : v;
    }

    public static String url() {
        String host = env("MYSQLHOST", "localhost");
        String port = env("MYSQLPORT", "3306");
        String db = env("MYSQLDATABASE", "bolbbang");
        return "jdbc:mysql://" + host + ":" + port + "/" + db
                + "?serverTimezone=Asia/Seoul&characterEncoding=UTF-8&useSSL=false&allowPublicKeyRetrieval=true"
                // DB 쪽 NOW()·CURRENT_TIMESTAMP도 한국 시간으로 (MySQL 서버 기본은 UTC)
                + "&sessionVariables=time_zone='%2B09:00'";
    }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(url(), env("MYSQLUSER", "root"), env("MYSQLPASSWORD", ""));
    }
}
