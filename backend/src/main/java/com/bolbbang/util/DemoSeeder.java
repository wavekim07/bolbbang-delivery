package com.bolbbang.util;

import com.bolbbang.promise.Codes;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.mindrot.jbcrypt.BCrypt;

/**
 * 체험 계정 (12-21, PRD P2 "체험 계정"). 환경변수 DEMO_PASSWORD 가 있을 때만, 서버 시작 때 한 번 만든다.
 * 아이디 demo(닉네임 볼빵이) + 친구 회원 demo_minsu(민수)·demo_jieun(지은) + 비회원 하은.
 * 모든 상태(예정·날짜 미정·확인 필요·삼켜버렸어요·수령 대기·반송·지켰어요·인사로만·끝냄·퉁침·다시 꺼냄)와
 * 기다리는 제안, 퉁칠 수 있는 짝을 지금 시각 기준으로 넣는다. 이미 demo 아이디가 있으면 아무것도 안 함.
 * 비밀번호는 코드·GitHub에 두지 않고 Railway 변수로만 받음.
 */
public final class DemoSeeder {
    private DemoSeeder() {}

    public static final String DEMO_ID = "demo";

    /** 결과를 한 줄로 돌려줌 (Railway 로그에 남김). 비밀번호 값은 절대 남기지 않음 */
    public static String seed(Connection c, String password) throws SQLException {
        if (password == null || password.isBlank()) return "DEMO_PASSWORD 없음 → 체험 계정 안 만듦";
        if (password.length() < 8) return "DEMO_PASSWORD가 8자보다 짧음 → 체험 계정 안 만듦";
        if (exists(c, DEMO_ID)) {
            // 체험 계정 3개가 모두 있으면(이 클래스가 만든 것) 비밀번호를 지금 DEMO_PASSWORD 로 맞춤. 기록은 그대로
            if (!(exists(c, "demo_minsu") && exists(c, "demo_jieun"))) return "demo 아이디가 이미 있음(체험 계정 아님) → 그대로 둠";
            if (matches(c, DEMO_ID, password)) return "체험 계정이 이미 있음 → 그대로 둠";
            String hash = BCrypt.hashpw(password, BCrypt.gensalt(10));
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE members SET password_hash = ? WHERE login_id IN ('demo', 'demo_minsu', 'demo_jieun')")) {
                ps.setString(1, hash);
                ps.executeUpdate();
            }
            return "체험 계정 비밀번호를 지금 DEMO_PASSWORD 로 바꿈 (기록은 그대로)";
        }
        boolean auto = c.getAutoCommit();
        c.setAutoCommit(false);
        try {
            fill(c, BCrypt.hashpw(password, BCrypt.gensalt(10)));
            c.commit();
            return "체험 계정 demo 와 기록을 만들었음";
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(auto);
        }
    }

    /** 세 체험 회원의 번호. 셋 중 하나라도 없으면 null */
    private static long[] trio(Connection c) throws SQLException {
        long[] ids = new long[3];
        String[] names = {DEMO_ID, "demo_minsu", "demo_jieun"};
        for (int i = 0; i < 3; i++) {
            try (PreparedStatement ps = c.prepareStatement("SELECT member_id FROM members WHERE login_id = ?")) {
                ps.setString(1, names[i]);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return null;
                    ids[i] = rs.getLong(1);
                }
            }
        }
        return ids;
    }

    /**
     * 체험 계정 되돌리기 (12-21, 관리자 설정). 세 체험 회원이 보내거나 받은 영수증과 그 제안·이력·신고·읽음 기록을
     * 모두 지우고 처음 기록을 다시 심는다. 회원 3명과 비밀번호는 그대로, 체험 계정의 로그인은 모두 풀림.
     * 체험 계정과 주고받은 다른 회원의 영수증도 함께 지워짐(관리자 화면에 안내). 한 트랜잭션이라 중간에 실패하면 원래대로.
     * @return 지운 영수증 수, 체험 계정이 없으면 -1
     */
    public static int reset(Connection c) throws SQLException {
        boolean auto = c.getAutoCommit();
        c.setAutoCommit(false);
        try {
            long[] t = trio(c);
            if (t == null) {
                c.rollback();
                return -1;
            }
            String in = "(" + t[0] + "," + t[1] + "," + t[2] + ")"; // 숫자 3개뿐이라 그대로 넣어도 안전
            String set = "(SELECT promise_id FROM (SELECT promise_id FROM promises WHERE issuer_id IN " + in
                    + " OR receiver_id IN " + in + ") x)";
            String props = "(SELECT proposal_id FROM (SELECT proposal_id FROM proposals WHERE promise_id IN " + set
                    + " OR partner_promise_id IN " + set + ") y)";
            int removed;
            try (Statement st = c.createStatement()) {
                try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM promises WHERE issuer_id IN " + in + " OR receiver_id IN " + in)) {
                    rs.next();
                    removed = rs.getInt(1);
                }
                st.executeUpdate("DELETE FROM promise_events WHERE promise_id IN " + set + " OR proposal_id IN " + props);
                st.executeUpdate("DELETE FROM member_promise_views WHERE promise_id IN " + set + " OR member_id IN " + in);
                st.executeUpdate("DELETE FROM reports WHERE promise_id IN " + set + " OR reporter_id IN " + in);
                st.executeUpdate("DELETE FROM proposals WHERE promise_id IN " + set + " OR partner_promise_id IN " + set);
                st.executeUpdate("DELETE FROM promises WHERE issuer_id IN " + in + " OR receiver_id IN " + in);
                st.executeUpdate("DELETE FROM notice_seen WHERE member_id IN " + in);
                st.executeUpdate("DELETE FROM login_tokens WHERE member_id IN " + in);
            }
            fill(c, null);
            c.commit();
            return removed;
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(auto);
        }
    }

    /** 처음 기록 심기. hash 가 null 이면 이미 있는 회원을 그대로 씀(되돌리기) */
    private static void fill(Connection c, String hash) throws SQLException {
        {
            long me = member(c, DEMO_ID, "볼빵이", hash);
            long minsu = member(c, "demo_minsu", "민수", hash);
            long jieun = member(c, "demo_jieun", "지은", hash);
            Integer meal = template(c, "MEAL"), drink = template(c, "DRINK"), doIt = template(c, "DO");
            LocalDateTime now = Kst.now();
            LocalDate today = now.toLocalDate();

            // 진행 중
            promise(c, me, minsu, "민수", "GIVE", meal, "삼겹살 쏜다", today.plusDays(5), "합정역 근처", "ACTIVE", now.minusDays(4), now.minusDays(3), null);
            long p2 = promise(c, minsu, me, "볼빵이", "GIVE", drink, "아아 한 잔 쏜다", null, null, "ACTIVE", now.minusDays(3), now.minusDays(2), null);
            promise(c, me, jieun, "지은", "GIVE", meal, "마라탕 쏜다", today.minusDays(2), null, "ACTIVE", now.minusDays(9), now.minusDays(8), null);
            promise(c, jieun, me, "볼빵이", "GIVE", meal, "떡볶이 쏜다", null, null, "ACTIVE", now.minusDays(46), now.minusDays(45), null);
            promise(c, me, null, "하은", "GIVE", null, "영화 보여 줄게", null, null, "ACTIVE", now.minusDays(41), now.minusDays(40), null);
            promise(c, minsu, me, "볼빵이", "GIVE", meal, "피자 한 판 쏜다", null, null, "ACTIVE", now.minusDays(1), now.minusDays(1), null);
            // 받을 게 하나 더 (잔고에 도토리가 쌓이게)
            promise(c, me, minsu, "민수", "TAKE", drink, "커피 얻어먹기", null, null, "ACTIVE", now.minusDays(6), now.minusDays(6), null);

            // 수령 대기 / 반송
            promise(c, me, null, "민수", "GIVE", meal, "치킨 한 마리 쏜다", null, null, "PENDING", now.minusDays(1), null, null);
            promise(c, me, null, "하은", "GIVE", drink, "카페라떼 쏜다", null, null, "PENDING", now.minusDays(10), null, null);

            // 지난 것
            long done = promise(c, minsu, me, "볼빵이", "GIVE", null, "생일 케이크 사 줄게", today.minusDays(30), null, "DONE", now.minusDays(62), now.minusDays(61), now.minusDays(30));
            proposal(c, done, "DONE", null, null, me, "맛있었어 고마워", "APPROVED", now.minusDays(30).minusHours(2), now.minusDays(30));
            promise(c, me, minsu, "민수", "GIVE", drink, "카페 디저트 쏜다", null, null, "GREETING", now.minusDays(15), now.minusDays(14), null);
            long closed = promise(c, jieun, me, "볼빵이", "GIVE", null, "노래방 쏜다", null, null, "CLOSED", now.minusDays(95), now.minusDays(94), now.minusDays(50));
            proposal(c, closed, "CLOSE", null, null, jieun, "인사로 남길게요", "APPROVED", now.minusDays(51), now.minusDays(50));

            // 삼켜졌다가 퉤! 다시 꺼낸 약속 (받은 지 70일, 40일 전에 삼켜짐 → 20일 전에 날짜 잡음)
            long spit = promise(c, me, jieun, "지은", "GIVE", doIt, "이사 도와줄게", today.plusDays(3), null, "ACTIVE", now.minusDays(71), now.minusDays(70), null);
            proposal(c, spit, "EXTEND", null, today.plusDays(3), me, "퉤! 다시 꺼냈어요", "APPROVED", now.minusDays(21), now.minusDays(20));

            // 퉁친 짝
            long s1 = promise(c, me, minsu, "민수", "GIVE", meal, "곱창 쏜다", null, null, "SETTLED", now.minusDays(26), now.minusDays(25), now.minusDays(10));
            long s2 = promise(c, minsu, me, "볼빵이", "GIVE", null, "빙수 쏜다", null, null, "SETTLED", now.minusDays(24), now.minusDays(24), now.minusDays(10));
            long sp = proposal(c, s1, "SETTLE", s2, null, me, "이번 건 서로 퉁치자!", "APPROVED", now.minusDays(11), now.minusDays(10));
            event(c, s2, minsu, null, "SETTLE", sp, "‘곱창 쏜다’와 맞바꿈", now.minusDays(10));

            // 기다리는 제안: 민수가 "아아 한 잔" 날짜를 정하자고 함 → 볼빵이가 수락/거절
            proposal(c, p2, "EXTEND", null, today.plusDays(4), minsu, "그 주는 바빠서…", "WAITING", now.minusHours(3), null);
        }
    }

    private static boolean matches(Connection c, String loginId, String password) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT password_hash FROM members WHERE login_id = ?")) {
            ps.setString(1, loginId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() && BCrypt.checkpw(password, rs.getString(1)); }
        }
    }

    private static boolean exists(Connection c, String loginId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM members WHERE login_id = ?")) {
            ps.setString(1, loginId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    private static long member(Connection c, String loginId, String nick, String hash) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT member_id FROM members WHERE login_id = ?")) {
            ps.setString(1, loginId);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getLong(1); }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO members (login_id, password_hash, nickname) VALUES (?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, loginId);
            ps.setString(2, hash);
            ps.setString(3, nick);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); return rs.getLong(1); }
        }
    }

    private static Integer template(Connection c, String kind) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT template_id FROM promise_templates WHERE kind = ? ORDER BY template_id LIMIT 1")) {
            ps.setString(1, kind);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : null; }
        }
    }

    /** 약속 + 발행·수령 이력. 기준일은 삼켜짐 30일·반송 7일로 고정(시연 화면이 설정과 상관없이 같게) */
    private static long promise(Connection c, long issuer, Long receiver, String receiverName, String dir, Integer template,
                                String content, LocalDate due, String place, String status,
                                LocalDateTime created, LocalDateTime accepted, LocalDateTime closedAt) throws SQLException {
        long id;
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO promises (code, issuer_id, receiver_id, receiver_name, direction, template_id, content, due_date, place_note, "
                        + "status, gulp_days, return_days, created_at, accepted_at, closed_at) VALUES (?,?,?,?,?,?,?,?,?,?,30,7,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, Codes.next());
            ps.setLong(2, issuer);
            if (receiver == null) ps.setNull(3, Types.BIGINT); else ps.setLong(3, receiver);
            ps.setString(4, receiverName);
            ps.setString(5, dir);
            if (template == null) ps.setNull(6, Types.INTEGER); else ps.setInt(6, template);
            ps.setString(7, content);
            ps.setObject(8, due);
            ps.setString(9, place);
            ps.setString(10, status);
            ps.setObject(11, created);
            ps.setObject(12, accepted); // LocalDateTime 그대로(시간대 변환 없이 한국 시간)
            ps.setObject(13, closedAt); // LocalDateTime 그대로(시간대 변환 없이 한국 시간)
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); id = rs.getLong(1); }
        }
        event(c, id, issuer, null, "ISSUE", null, null, created);
        if (accepted != null) {
            String action = "GREETING".equals(status) ? "GREET" : "ACCEPT";
            if (receiver != null) event(c, id, receiver, null, action, null, null, accepted);
            else event(c, id, null, receiverName, action, null, null, accepted);
        }
        return id;
    }

    /** 제안 + 제안·결정 이력. 결정은 제안한 사람의 상대가 함 */
    private static long proposal(Connection c, long promiseId, String type, Long partner, LocalDate newDue, long proposer,
                                 String memo, String state, LocalDateTime at, LocalDateTime decidedAt) throws SQLException {
        long id;
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO proposals (promise_id, type, partner_promise_id, new_due_date, proposer_id, memo, state, created_at, decided_at) "
                        + "VALUES (?,?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, promiseId);
            ps.setString(2, type);
            if (partner == null) ps.setNull(3, Types.BIGINT); else ps.setLong(3, partner);
            ps.setObject(4, newDue);
            ps.setLong(5, proposer);
            ps.setString(6, memo);
            ps.setString(7, state);
            ps.setObject(8, at);
            ps.setObject(9, decidedAt); // LocalDateTime 그대로(시간대 변환 없이 한국 시간)
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); id = rs.getLong(1); }
        }
        event(c, promiseId, proposer, null, "PROPOSE_" + type, id, memo, at);
        if (decidedAt != null) {
            Long other = otherSide(c, promiseId, proposer);
            if (other != null) event(c, promiseId, other, null, "APPROVE", id, null, decidedAt);
            else event(c, promiseId, null, receiverName(c, promiseId), "APPROVE", id, null, decidedAt);
        }
        return id;
    }

    private static Long otherSide(Connection c, long promiseId, long who) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT issuer_id, receiver_id FROM promises WHERE promise_id = ?")) {
            ps.setLong(1, promiseId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                long issuer = rs.getLong(1);
                long recv = rs.getLong(2);
                boolean noRecv = rs.wasNull();
                if (issuer == who) return noRecv ? null : recv;
                return issuer;
            }
        }
    }

    private static String receiverName(Connection c, long promiseId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT receiver_name FROM promises WHERE promise_id = ?")) {
            ps.setLong(1, promiseId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getString(1); }
        }
    }

    private static void event(Connection c, long promiseId, Long member, String actorName, String action, Long proposalId,
                              String memo, LocalDateTime at) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO promise_events (promise_id, member_id, actor_name, action, proposal_id, memo, created_at) VALUES (?,?,?,?,?,?,?)")) {
            ps.setLong(1, promiseId);
            if (member == null) ps.setNull(2, Types.BIGINT); else ps.setLong(2, member);
            ps.setString(3, member == null ? actorName : null);
            ps.setString(4, action);
            if (proposalId == null) ps.setNull(5, Types.BIGINT); else ps.setLong(5, proposalId);
            ps.setString(6, memo);
            ps.setObject(7, at);
            ps.executeUpdate();
        }
    }
}
