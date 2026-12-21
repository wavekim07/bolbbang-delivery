package com.bolbbang.promise;

import com.bolbbang.util.Db;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/** promises + promise_events. 상태를 바꾸는 일은 이력과 함께 한 트랜잭션으로 */
public class PromiseDao {

    public record NewPromise(long issuerId, String direction, Integer templateId, String receiverName,
                             String content, LocalDate dueDate, String placeNote) {}

    public record Promise(long id, String code, long issuerId, String issuerName, Long receiverId,
                          String receiverName, String direction, Integer templateId, String templateKind,
                          String content, LocalDate dueDate, String placeNote, String status,
                          int gulpDays, int returnDays, LocalDateTime createdAt, LocalDateTime acceptedAt,
                          boolean hidden) {}

    /** 발행: 기준일을 settings에서 읽어 약속에 복사 → INSERT → 이력(ISSUE). 코드가 겹치면 새로 뽑아 다시 시도 */
    public Promise issue(NewPromise p) throws SQLException {
        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try {
                if (p.templateId() != null && !templateActive(c, p.templateId())) {
                    c.rollback();
                    return null;
                }
                Map<String, Integer> days = settings(c);
                long id = -1;
                for (int attempt = 0; attempt < 3 && id < 0; attempt++) {
                    id = insert(c, p, Codes.next(), days.getOrDefault("GULP_DAYS", 30), days.getOrDefault("RETURN_DAYS", 7));
                }
                if (id < 0) throw new SQLException("코드 생성 3번 연속 충돌");
                event(c, id, p.issuerId(), "ISSUE", null);
                c.commit();
                return find(c, id);
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private static boolean templateActive(Connection c, int templateId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM promise_templates WHERE template_id = ? AND is_active = TRUE")) {
            ps.setInt(1, templateId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static Map<String, Integer> settings(Connection c) throws SQLException {
        Map<String, Integer> out = new HashMap<>();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT setting_key, setting_value FROM settings WHERE setting_key IN ('GULP_DAYS','RETURN_DAYS')");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                try {
                    out.put(rs.getString(1), Integer.parseInt(rs.getString(2).trim()));
                } catch (NumberFormatException ignored) {
                    // 잘못된 값이면 기본값 사용
                }
            }
        }
        return out;
    }

    /** 성공하면 새 번호, 코드가 겹치면 -1 */
    private static long insert(Connection c, NewPromise p, String code, int gulp, int ret) throws SQLException {
        String sql = "INSERT INTO promises (code, issuer_id, receiver_name, direction, template_id, content, "
                + "due_date, place_note, gulp_days, return_days) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, code);
            ps.setLong(2, p.issuerId());
            ps.setString(3, p.receiverName());
            ps.setString(4, p.direction());
            if (p.templateId() == null) ps.setNull(5, Types.INTEGER); else ps.setInt(5, p.templateId());
            ps.setString(6, p.content());
            if (p.dueDate() == null) ps.setNull(7, Types.DATE); else ps.setDate(7, Date.valueOf(p.dueDate()));
            ps.setString(8, p.placeNote());
            ps.setInt(9, gulp);
            ps.setInt(10, ret);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLIntegrityConstraintViolationException dup) {
            return -1;
        }
    }

    private static void event(Connection c, long promiseId, long memberId, String action, String memo)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO promise_events (promise_id, member_id, action, memo) VALUES (?,?,?,?)")) {
            ps.setLong(1, promiseId);
            ps.setLong(2, memberId);
            ps.setString(3, action);
            ps.setString(4, memo);
            ps.executeUpdate();
        }
    }

    public Promise find(long id) throws SQLException {
        try (Connection c = Db.get()) {
            return find(c, id);
        }
    }

    private static final String SELECT = "SELECT p.*, m.nickname AS issuer_name, t.kind AS template_kind FROM promises p "
            + "JOIN members m ON m.member_id = p.issuer_id "
            + "LEFT JOIN promise_templates t ON t.template_id = p.template_id ";

    private static Promise find(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + "WHERE p.promise_id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private static Promise map(ResultSet rs) throws SQLException {
        Date due = rs.getDate("due_date");
        Timestamp acc = rs.getTimestamp("accepted_at");
        long recv = rs.getLong("receiver_id");
        Long receiverId = rs.wasNull() ? null : recv;
        int tid = rs.getInt("template_id");
        Integer templateId = rs.wasNull() ? null : tid;
        return new Promise(rs.getLong("promise_id"), rs.getString("code"), rs.getLong("issuer_id"),
                rs.getString("issuer_name"), receiverId, rs.getString("receiver_name"),
                rs.getString("direction"), templateId, rs.getString("template_kind"),
                rs.getString("content"), due == null ? null : due.toLocalDate(), rs.getString("place_note"),
                rs.getString("status"), rs.getInt("gulp_days"), rs.getInt("return_days"),
                rs.getTimestamp("created_at").toLocalDateTime(), acc == null ? null : acc.toLocalDateTime(),
                rs.getBoolean("is_hidden"));
    }

    /** 영수증함 (F8): 내가 보냈거나 받은 것. 관리자가 숨긴 것, 내가 화면에서 닫은 것(HIDDEN)은 뺌 */
    /** 홈용: 내가 답해야 할(상대가 한) 기다리는 제안이 걸린 내 약속 번호. 퉁치기면 짝 영수증도 포함 */
    public java.util.Set<Long> toAnswerIds(long memberId) throws SQLException {
        String sql = "SELECT x.promise_id, x.partner_promise_id FROM proposals x JOIN promises p ON p.promise_id = x.promise_id "
                + "WHERE x.state = 'WAITING' AND (p.issuer_id = ? OR p.receiver_id = ?) AND (x.proposer_id IS NULL OR x.proposer_id <> ?)";
        java.util.Set<Long> out = new java.util.HashSet<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, memberId);
            ps.setLong(2, memberId);
            ps.setLong(3, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(rs.getLong(1));
                    long partner = rs.getLong(2);
                    if (!rs.wasNull()) out.add(partner);
                }
            }
        }
        return out;
    }

    /** 잔고용: 기다리는 제안이 걸린(퉁치기 짝 포함) 내 약속 번호. 이런 약속은 퉁치기 목록에서 뺌 */
    public java.util.Set<Long> busyIds(long memberId) throws SQLException {
        String sql = "SELECT x.promise_id, x.partner_promise_id FROM proposals x JOIN promises p ON p.promise_id = x.promise_id "
                + "WHERE x.state = 'WAITING' AND (p.issuer_id = ? OR p.receiver_id = ?)";
        java.util.Set<Long> out = new java.util.HashSet<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, memberId);
            ps.setLong(2, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(rs.getLong(1));
                    long partner = rs.getLong(2);
                    if (!rs.wasNull()) out.add(partner);
                }
            }
        }
        return out;
    }

    /** Recap용: 내 약속 중 삼켜진 뒤(받은 날 + gulp_days 이후) 날짜 잡기가 승인된 약속 번호 = "퉤! 꺼낸" 약속 */
    public java.util.Set<Long> spitIds(long memberId) throws SQLException {
        String sql = "SELECT DISTINCT p.promise_id FROM promises p JOIN proposals x ON x.promise_id = p.promise_id "
                + "WHERE (p.issuer_id = ? OR p.receiver_id = ?) AND p.accepted_at IS NOT NULL AND x.type = 'EXTEND' "
                + "AND x.state = 'APPROVED' AND x.decided_at >= p.accepted_at + INTERVAL p.gulp_days DAY";
        java.util.Set<Long> out = new java.util.HashSet<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, memberId);
            ps.setLong(2, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(rs.getLong(1));
            }
        }
        return out;
    }

    public java.util.List<Promise> listMine(long memberId) throws SQLException {
        String sql = SELECT + "LEFT JOIN member_promise_views v ON v.promise_id = p.promise_id AND v.member_id = ? "
                + "WHERE (p.issuer_id = ? OR p.receiver_id = ?) AND p.is_hidden = FALSE AND v.member_id IS NULL "
                + "ORDER BY p.created_at DESC LIMIT 500";
        java.util.List<Promise> out = new java.util.ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, memberId);
            ps.setLong(2, memberId);
            ps.setLong(3, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(map(rs));
            }
        }
        return out;
    }

    public record Event(String actor, String action, String memo, LocalDateTime at) {}

    /** 이력 (S6): 오래된 것부터. 회원이면 닉네임, 비회원이면 적은 이름 */
    public java.util.List<Event> events(long promiseId) throws SQLException {
        String sql = "SELECT COALESCE(m.nickname, e.actor_name) AS actor, e.action, e.memo, e.created_at "
                + "FROM promise_events e LEFT JOIN members m ON m.member_id = e.member_id "
                + "WHERE e.promise_id = ? ORDER BY e.created_at, e.event_id";
        java.util.List<Event> out = new java.util.ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, promiseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new Event(rs.getString(1), rs.getString(2), rs.getString(3),
                            rs.getTimestamp(4).toLocalDateTime()));
                }
            }
        }
        return out;
    }

    public Promise findByCode(String code) throws SQLException {
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement("SELECT promise_id FROM promises WHERE code = ?")) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? find(c, rs.getLong(1)) : null;
            }
        }
    }

    /**
     * 수령 (W1): 수령 대기이고 반송 기한 안일 때만 한 번 바뀜. 동시에 두 번 눌러도 WHERE status='PENDING'이라 한 번만 성공.
     * 회원이면 receiver_id도 넣음 (보낸 사람 본인은 못 받음). 이력은 회원이면 member_id, 비회원이면 actor_name.
     * @return 바뀌었으면 true
     */
    /** 받은 사람 이름은 보낸 사람이 적은 그대로 둔다(받는 쪽이 바꿀 수 없음, 12-11 결정) */
    public boolean receive(String code, String newStatus, Long receiverId) throws SQLException {
        String action = switch (newStatus) {
            case "ACTIVE" -> "ACCEPT";
            case "GREETING" -> "GREET";
            case "DECLINED" -> "DECLINE";
            default -> throw new IllegalArgumentException(newStatus);
        };
        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try {
                long id;
                String receiverName;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT promise_id, receiver_name FROM promises WHERE code = ? AND status = 'PENDING' AND is_hidden = FALSE "
                                + "AND created_at + INTERVAL return_days DAY > NOW() AND (? IS NULL OR issuer_id <> ?) FOR UPDATE")) {
                    ps.setString(1, code);
                    if (receiverId == null) { ps.setNull(2, Types.BIGINT); ps.setNull(3, Types.BIGINT); }
                    else { ps.setLong(2, receiverId); ps.setLong(3, receiverId); }
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return false; }
                        id = rs.getLong(1);
                        receiverName = rs.getString(2);
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE promises SET status = ?, receiver_id = ?, accepted_at = NOW(), "
                                + "closed_at = CASE WHEN ? = 'ACTIVE' THEN NULL ELSE NOW() END WHERE promise_id = ?")) {
                    ps.setString(1, newStatus);
                    if (receiverId == null) ps.setNull(2, Types.BIGINT); else ps.setLong(2, receiverId);
                    ps.setString(3, newStatus);
                    ps.setLong(4, id);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO promise_events (promise_id, member_id, actor_name, action) VALUES (?,?,?,?)")) {
                    ps.setLong(1, id);
                    if (receiverId == null) { ps.setNull(2, Types.BIGINT); ps.setString(3, receiverName); }
                    else { ps.setLong(2, receiverId); ps.setNull(3, Types.VARCHAR); }
                    ps.setString(4, action);
                    ps.executeUpdate();
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /**
     * 신고 (F7). 장난 신고 막기(12-11 피클 검토): 회원은 같은 영수증에 한 번만,
     * 비회원까지 합쳐 한 영수증에 1시간 5건까지만 받음. 받았으면 true
     */
    public boolean report(long promiseId, Long reporterId, String reason) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(
                "INSERT INTO reports (promise_id, reporter_id, reason) SELECT ?, ?, ? FROM DUAL "
                        + "WHERE (? IS NULL OR NOT EXISTS (SELECT 1 FROM reports WHERE promise_id = ? AND reporter_id = ?)) "
                        + "AND (SELECT COUNT(*) FROM reports WHERE promise_id = ? AND created_at > NOW() - INTERVAL 1 HOUR) < 5")) {
            ps.setLong(1, promiseId);
            if (reporterId == null) ps.setNull(2, Types.BIGINT); else ps.setLong(2, reporterId);
            ps.setString(3, reason);
            if (reporterId == null) { ps.setNull(4, Types.BIGINT); ps.setNull(6, Types.BIGINT); }
            else { ps.setLong(4, reporterId); ps.setLong(6, reporterId); }
            ps.setLong(5, promiseId);
            ps.setLong(7, promiseId);
            return ps.executeUpdate() == 1;
        }
    }

    /** 보내기 취소: 내가 보냈고 아직 수령 대기일 때만. 바뀐 줄이 없으면 false */
    public boolean cancel(long promiseId, long issuerId) throws SQLException {
        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE promises SET status = 'CANCELED', closed_at = NOW() "
                            + "WHERE promise_id = ? AND issuer_id = ? AND status = 'PENDING'")) {
                ps.setLong(1, promiseId);
                ps.setLong(2, issuerId);
                if (ps.executeUpdate() != 1) {
                    c.rollback();
                    return false;
                }
                event(c, promiseId, issuerId, "CANCEL", null);
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /**
     * 조용히 닫기 (F11): 삼켜버린 영수증을 내 영수증함에서만 숨김. 상대 화면·이력에는 아무 변화 없음(이벤트도 안 남김).
     * 조건: 내가 보낸 사람이나 받은 사람, 진행 중(ACTIVE), 날짜 없음, 받은 지 기준일(gulp_days) 지남
     */
    public boolean hideGulped(long promiseId, long memberId) throws SQLException {
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(
                "INSERT IGNORE INTO member_promise_views (member_id, promise_id) "
                        + "SELECT ?, promise_id FROM promises WHERE promise_id = ? AND (issuer_id = ? OR receiver_id = ?) "
                        + "AND status = 'ACTIVE' AND due_date IS NULL AND accepted_at + INTERVAL gulp_days DAY <= NOW()")) {
            ps.setLong(1, memberId);
            ps.setLong(2, promiseId);
            ps.setLong(3, memberId);
            ps.setLong(4, memberId);
            ps.executeUpdate();
        }
        // 이미 숨겨져 있어도 성공으로 봄
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM member_promise_views WHERE member_id = ? AND promise_id = ?")) {
            ps.setLong(1, memberId);
            ps.setLong(2, promiseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
