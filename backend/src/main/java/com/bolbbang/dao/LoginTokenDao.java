package com.bolbbang.dao;

import com.bolbbang.util.Db;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.HexFormat;

/**
 * 로그인 유지 토큰 (12-11, 파도김 결정: 재배포해도 로그인 유지).
 * 쿠키에는 무작위 토큰을 주고, DB에는 그 SHA-256 값만 저장한다.
 * DB가 새어도 토큰 원문은 없어서 그대로 로그인할 수 없음.
 */
public class LoginTokenDao {
    public static final int DAYS = 14;
    private static final SecureRandom RANDOM = new SecureRandom();

    public record Who(long memberId, String nickname) {}

    /** 새 토큰을 만들어 저장하고 원문을 돌려줌. 만료된 토큰은 이때 같이 지움 */
    public String create(long memberId) throws SQLException {
        byte[] raw = new byte[32];
        RANDOM.nextBytes(raw);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        try (Connection c = Db.get()) {
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM login_tokens WHERE expires_at < NOW()")) {
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO login_tokens (token_hash, member_id, expires_at) VALUES (?, ?, NOW() + INTERVAL " + DAYS + " DAY)")) {
                ps.setString(1, hash(token));
                ps.setLong(2, memberId);
                ps.executeUpdate();
            }
        }
        return token;
    }

    /** 살아 있는 토큰이면 회원 번호·닉네임, 아니면 null */
    public Who find(String token) throws SQLException {
        if (token == null || token.length() != 43) return null;
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(
                "SELECT m.member_id, m.nickname FROM login_tokens t JOIN members m ON m.member_id = t.member_id "
                        + "WHERE t.token_hash = ? AND t.expires_at > NOW()")) {
            ps.setString(1, hash(token));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Who(rs.getLong(1), rs.getString(2)) : null;
            }
        }
    }

    public void delete(String token) throws SQLException {
        if (token == null) return;
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement("DELETE FROM login_tokens WHERE token_hash = ?")) {
            ps.setString(1, hash(token));
            ps.executeUpdate();
        }
    }

    static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
