package com.bolbbang.promise;

import com.bolbbang.util.Db;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 제안 (F10): 지켰어요(DONE)·날짜 바꾸기(EXTEND)·끝내기(CLOSE)·퉁치기(SETTLE, F18).
 * 규칙 1: 바꾸는 일은 모두 "제안 → 상대 수락". 상대가 수락해야 약속이 바뀜.
 * 규칙 2: 약속당 기다리는 제안은 1개 (DB의 UNIQUE(promise_id, active_flag)가 막음).
 * 규칙 3: 수락·거절·철회는 약속 줄을 먼저 잠그고(FOR UPDATE) 제안·약속·이력을 한 트랜잭션으로 바꿈.
 */
public class ProposalDao {

    /** 약속에서 내 자리: 보낸 사람 쪽 / 받은 사람 쪽 */
    public enum Side { ISSUER, RECEIVER }

    /** 누가 했는지: 회원이면 memberId, 링크로 들어온 비회원이면 name */
    public record Actor(Side side, Long memberId, String name) {}

    public enum Result { OK, NOT_FOUND, NOT_ACTIVE, WAITING_EXISTS, NOT_ALLOWED }

    /** promiseId = 제안이 걸린 영수증. 퉁치기면 partnerId·partnerContent 에 맞바꿀 영수증 */
    public record Waiting(long id, long promiseId, String type, LocalDate newDueDate, String memo, Side proposerSide,
                          Long proposerId, String proposerName, LocalDateTime createdAt, Long partnerId, String partnerContent) {}

    private record Locked(long issuerId, String status) {}

    private static Locked lock(Connection c, long promiseId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT issuer_id, status FROM promises WHERE promise_id = ? AND is_hidden = FALSE FOR UPDATE")) {
            ps.setLong(1, promiseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Locked(rs.getLong(1), rs.getString(2)) : null;
            }
        }
    }

    private static void event(Connection c, long promiseId, Actor a, String action, Long proposalId, String memo)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO promise_events (promise_id, member_id, actor_name, action, proposal_id, memo) VALUES (?,?,?,?,?,?)")) {
            ps.setLong(1, promiseId);
            if (a.memberId() != null) { ps.setLong(2, a.memberId()); ps.setNull(3, Types.VARCHAR); }
            else { ps.setNull(2, Types.BIGINT); ps.setString(3, a.name()); }
            ps.setString(4, action);
            if (proposalId == null) ps.setNull(5, Types.BIGINT); else ps.setLong(5, proposalId);
            ps.setString(6, memo);
            ps.executeUpdate();
        }
    }

    /** 제안하기. 진행 중(ACTIVE)인 약속에만 */
    public Result propose(long promiseId, Actor a, String type, LocalDate newDue, String memo) throws SQLException {
        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try {
                Locked p = lock(c, promiseId);
                if (p == null) { c.rollback(); return Result.NOT_FOUND; }
                if (!"ACTIVE".equals(p.status())) { c.rollback(); return Result.NOT_ACTIVE; }
                if (partnerOfWaiting(c, promiseId)) { c.rollback(); return Result.WAITING_EXISTS; }
                long pid;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO proposals (promise_id, type, new_due_date, proposer_id, proposer_name, memo) VALUES (?,?,?,?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, promiseId);
                    ps.setString(2, type);
                    if (newDue == null) ps.setNull(3, Types.DATE); else ps.setDate(3, Date.valueOf(newDue));
                    if (a.memberId() != null) { ps.setLong(4, a.memberId()); ps.setNull(5, Types.VARCHAR); }
                    else { ps.setNull(4, Types.BIGINT); ps.setString(5, a.name()); }
                    ps.setString(6, memo);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); pid = rs.getLong(1); }
                } catch (SQLIntegrityConstraintViolationException dup) {
                    c.rollback();
                    return Result.WAITING_EXISTS; // 기다리는 제안이 이미 있음 (DB 제약)
                }
                event(c, promiseId, a, "PROPOSE_" + type, pid, memo);
                c.commit();
                return Result.OK;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** 수락(APPROVE)·거절(REJECT): 제안한 쪽의 상대만. 수락하면 약속 상태를 바꿈 */
    public Result decide(long promiseId, long proposalId, Actor a, boolean approve) throws SQLException {
        return finish(promiseId, proposalId, a, approve ? "APPROVED" : "REJECTED");
    }

    /** 철회: 제안한 쪽만 */
    public Result withdraw(long promiseId, long proposalId, Actor a) throws SQLException {
        return finish(promiseId, proposalId, a, "WITHDRAWN");
    }

    private Result finish(long promiseId, long proposalId, Actor a, String newState) throws SQLException {
        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try {
                // 퉁치기면 두 영수증을 작은 번호부터 잠금 (두 사람이 동시에 처리해도 서로 기다리다 멈추지 않게)
                Long partner = partnerOf(c, proposalId, promiseId);
                if (partner != null && partner < promiseId) {
                    if (lock(c, partner) == null) { c.rollback(); return Result.NOT_FOUND; }
                }
                Locked p = lock(c, promiseId);
                if (partner != null && partner > promiseId && p != null) {
                    if (lock(c, partner) == null) { c.rollback(); return Result.NOT_FOUND; }
                }
                if (p == null) { c.rollback(); return Result.NOT_FOUND; }
                String type;
                LocalDate newDue;
                Side proposerSide;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT type, new_due_date, proposer_id FROM proposals "
                                + "WHERE proposal_id = ? AND promise_id = ? AND state = 'WAITING' FOR UPDATE")) {
                    ps.setLong(1, proposalId);
                    ps.setLong(2, promiseId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return Result.NOT_FOUND; }
                        type = rs.getString(1);
                        Date d = rs.getDate(2);
                        newDue = d == null ? null : d.toLocalDate();
                        long by = rs.getLong(3);
                        proposerSide = (!rs.wasNull() && by == p.issuerId()) ? Side.ISSUER : Side.RECEIVER;
                    }
                }
                boolean byProposer = a.side() == proposerSide;
                if ("WITHDRAWN".equals(newState) != byProposer) { c.rollback(); return Result.NOT_ALLOWED; }
                if ("APPROVED".equals(newState) && !"ACTIVE".equals(p.status())) { c.rollback(); return Result.NOT_ACTIVE; }

                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE proposals SET state = ?, decided_at = NOW() WHERE proposal_id = ?")) {
                    ps.setString(1, newState);
                    ps.setLong(2, proposalId);
                    ps.executeUpdate();
                }
                if ("APPROVED".equals(newState) && partner != null) {
                    // 퉁치기 수락: 두 영수증이 모두 아직 진행 중일 때만, 둘 다 SETTLED
                    if (!bothActive(c, promiseId, partner)) { c.rollback(); return Result.NOT_ACTIVE; }
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE promises SET status = 'SETTLED', closed_at = NOW() WHERE promise_id IN (?, ?)")) {
                        ps.setLong(1, promiseId);
                        ps.setLong(2, partner);
                        ps.executeUpdate();
                    }
                    // 짝 영수증 이력에도 남김: "‘이삿짐 옮겨 줄게’와 맞바꿈"
                    String pairContent;
                    try (PreparedStatement ps = c.prepareStatement("SELECT content FROM promises WHERE promise_id = ?")) {
                        ps.setLong(1, promiseId);
                        try (ResultSet rs = ps.executeQuery()) { rs.next(); pairContent = rs.getString(1); }
                    }
                    event(c, partner, a, "SETTLE", proposalId, "‘" + pairContent + "’와 맞바꿈");
                } else if ("APPROVED".equals(newState)) apply(c, promiseId, type, newDue);
                String action = switch (newState) {
                    case "APPROVED" -> "APPROVE";
                    case "REJECTED" -> "REJECT";
                    default -> "WITHDRAW";
                };
                event(c, promiseId, a, action, proposalId, null);
                c.commit();
                return Result.OK;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private static void apply(Connection c, long promiseId, String type, LocalDate newDue) throws SQLException {
        String sql = switch (type) {
            case "DONE" -> "UPDATE promises SET status = 'DONE', closed_at = NOW() WHERE promise_id = ?";
            case "CLOSE" -> "UPDATE promises SET status = 'CLOSED', closed_at = NOW() WHERE promise_id = ?";
            case "EXTEND" -> "UPDATE promises SET due_date = ? WHERE promise_id = ?";
            default -> throw new SQLException("아직 지원하지 않는 제안: " + type);
        };
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            if ("EXTEND".equals(type)) { ps.setDate(1, Date.valueOf(newDue)); ps.setLong(2, promiseId); }
            else ps.setLong(1, promiseId);
            ps.executeUpdate();
        }
    }

    private static Long partnerOf(Connection c, long proposalId, long promiseId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT partner_promise_id FROM proposals WHERE proposal_id = ? AND promise_id = ? AND type = 'SETTLE'")) {
            ps.setLong(1, proposalId);
            ps.setLong(2, promiseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                long v = rs.getLong(1);
                return rs.wasNull() ? null : v;
            }
        }
    }

    /** 이 영수증이 다른 영수증의 기다리는 퉁치기 제안에 묶여 있는지 */
    private static boolean partnerOfWaiting(Connection c, long promiseId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM proposals WHERE partner_promise_id = ? AND state = 'WAITING'")) {
            ps.setLong(1, promiseId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private static boolean hasWaiting(Connection c, long promiseId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM proposals WHERE (promise_id = ? OR partner_promise_id = ?) AND state = 'WAITING'")) {
            ps.setLong(1, promiseId);
            ps.setLong(2, promiseId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private static boolean bothActive(Connection c, long a, long b) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM promises WHERE promise_id IN (?, ?) AND status = 'ACTIVE' AND is_hidden = FALSE")) {
            ps.setLong(1, a);
            ps.setLong(2, b);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1) == 2; }
        }
    }

    /**
     * 퉁치기 제안 (F18). 두 영수증 모두 진행 중이고 기다리는 제안이 없어야 함.
     * 같은 두 사람·서로 반대 방향인지는 PromiseServlet이 Settle.check 로 먼저 확인함.
     * 제안은 promiseId 영수증에 걸고 partner_promise_id 에 상대 영수증을 적음.
     */
    public Result proposeSettle(long promiseId, long partnerId, Actor a, String memo) throws SQLException {
        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try {
                long first = Math.min(promiseId, partnerId), second = Math.max(promiseId, partnerId);
                if (lock(c, first) == null || lock(c, second) == null) { c.rollback(); return Result.NOT_FOUND; }
                if (!bothActive(c, promiseId, partnerId)) { c.rollback(); return Result.NOT_ACTIVE; }
                if (hasWaiting(c, promiseId) || hasWaiting(c, partnerId)) { c.rollback(); return Result.WAITING_EXISTS; }
                long pid;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO proposals (promise_id, type, partner_promise_id, proposer_id, memo) VALUES (?, 'SETTLE', ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, promiseId);
                    ps.setLong(2, partnerId);
                    ps.setLong(3, a.memberId());
                    ps.setString(4, memo);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); pid = rs.getLong(1); }
                } catch (SQLIntegrityConstraintViolationException dup) {
                    c.rollback();
                    return Result.WAITING_EXISTS;
                }
                event(c, promiseId, a, "PROPOSE_SETTLE", pid, memo);
                c.commit();
                return Result.OK;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** 기다리는 제안 (없으면 null). 다른 영수증의 퉁치기 상대로 묶인 경우도 찾음 */
    public Waiting waiting(long promiseId) throws SQLException {
        String sql = "SELECT pr.proposal_id, pr.type, pr.new_due_date, pr.memo, pr.proposer_id, "
                + "COALESCE(m.nickname, pr.proposer_name), pr.created_at, p.issuer_id, pr.promise_id, pr.partner_promise_id, "
                + "(SELECT CASE WHEN pr.promise_id = ? THEN q.content ELSE p.content END FROM promises q WHERE q.promise_id = pr.partner_promise_id) "
                + "FROM proposals pr "
                + "JOIN promises p ON p.promise_id = pr.promise_id LEFT JOIN members m ON m.member_id = pr.proposer_id "
                + "WHERE (pr.promise_id = ? OR pr.partner_promise_id = ?) AND pr.state = 'WAITING' LIMIT 1";
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, promiseId);
            ps.setLong(2, promiseId);
            ps.setLong(3, promiseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                Date d = rs.getDate(3);
                long by = rs.getLong(5);
                Long proposerId = rs.wasNull() ? null : by;
                boolean byIssuer = proposerId != null && by == rs.getLong(8);
                long home = rs.getLong(9);
                long partner = rs.getLong(10);
                Long partnerId = rs.wasNull() ? null : (home == promiseId ? partner : home);
                return new Waiting(rs.getLong(1), home, rs.getString(2), d == null ? null : d.toLocalDate(), rs.getString(4),
                        byIssuer ? Side.ISSUER : Side.RECEIVER, proposerId, rs.getString(6), rs.getTimestamp(7).toLocalDateTime(),
                        partnerId, rs.getString(11));
            }
        }
    }
}
