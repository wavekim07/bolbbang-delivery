package com.bolbbang.dao;

import com.bolbbang.util.Db;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import org.mindrot.jbcrypt.BCrypt;

/** members 테이블 읽기·쓰기. 비밀번호는 bcrypt 해시로만 저장 */
public class MemberDao {

    public record Member(long id, String loginId, String nickname, String role) {}

    /** 가입. 아이디가 이미 있으면 null */
    public Member create(String loginId, String password, String nickname) throws SQLException {
        String hash = BCrypt.hashpw(password, BCrypt.gensalt(10));
        String sql = "INSERT INTO members (login_id, password_hash, nickname) VALUES (?, ?, ?)";
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, loginId);
            ps.setString(2, hash);
            ps.setString(3, nickname);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return new Member(rs.getLong(1), loginId, nickname, "USER");
            }
        } catch (SQLIntegrityConstraintViolationException dup) {
            return null; // UNIQUE(login_id) 위반 = 같은 아이디가 동시에 가입된 경우까지 막음
        }
    }

    public boolean exists(String loginId) throws SQLException {
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM members WHERE login_id = ?")) {
            ps.setString(1, loginId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** 아이디·비밀번호가 맞으면 회원, 아니면 null */
    public Member login(String loginId, String password) throws SQLException {
        String sql = "SELECT member_id, password_hash, nickname, role FROM members WHERE login_id = ?";
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, loginId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    BCrypt.checkpw(password, DUMMY_HASH); // 없는 아이디도 같은 시간이 걸리게 해서 아이디 존재 여부를 숨김
                    return null;
                }
                if (!BCrypt.checkpw(password, rs.getString("password_hash"))) return null;
                return new Member(rs.getLong("member_id"), loginId, rs.getString("nickname"), rs.getString("role"));
            }
        }
    }

    public Member find(long memberId) throws SQLException {
        String sql = "SELECT login_id, nickname, role FROM members WHERE member_id = ?";
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Member(memberId, rs.getString("login_id"), rs.getString("nickname"), rs.getString("role"));
            }
        }
    }

    private static final String DUMMY_HASH = BCrypt.hashpw("no-such-user", BCrypt.gensalt(10));
}
