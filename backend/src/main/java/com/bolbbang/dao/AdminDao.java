package com.bolbbang.dao;

import com.bolbbang.util.Db;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 관리자 화면(W3, F15~F17)용 읽기·쓰기. 관리자 확인은 AdminServlet이 먼저 함 */
public class AdminDao {

    // ───── F15 신고 처리 ─────

    /** 신고된 약속 한 건 (같은 약속의 신고는 묶어서 보여 줌) */
    public record Reported(long promiseId, String content, String issuerName, String receiverName,
                           String status, boolean hidden, int openCount, int totalCount,
                           String reasons, Timestamp lastAt) {
        public String lastAtText() { return lastAt.toLocalDateTime().toString().replace('T', ' ').substring(0, 16); }
    }

    /** 미처리 신고가 있는 약속 먼저, 그다음 최근 신고 순. 최대 100건 */
    public List<Reported> reported() throws SQLException {
        String sql = "SELECT p.promise_id, p.content, m.nickname, p.receiver_name, p.status, p.is_hidden, "
                + "SUM(r.state = 'OPEN') AS open_cnt, COUNT(*) AS total_cnt, "
                + "GROUP_CONCAT(DISTINCT r.reason ORDER BY r.reason SEPARATOR ', ') AS reasons, MAX(r.created_at) AS last_at "
                + "FROM reports r JOIN promises p ON p.promise_id = r.promise_id JOIN members m ON m.member_id = p.issuer_id "
                + "GROUP BY p.promise_id, p.content, m.nickname, p.receiver_name, p.status, p.is_hidden "
                + "ORDER BY (SUM(r.state = 'OPEN') > 0) DESC, last_at DESC LIMIT 100";
        List<Reported> out = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(new Reported(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                        rs.getBoolean(6), rs.getInt(7), rs.getInt(8), rs.getString(9), rs.getTimestamp(10)));
            }
        }
        return out;
    }

    /**
     * 신고 처리. hide=숨기기(약속을 모두에게서 숨기고 미처리 신고를 HIDDEN으로),
     * dismiss=기각(미처리 신고만 DISMISSED, 약속은 그대로), show=다시 보이기(숨김만 풂, 신고 기록은 남김).
     * 한 트랜잭션으로 처리. 대상 약속에 신고가 없으면 false
     */
    public boolean handle(long promiseId, String action, long adminId) throws SQLException {
        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM reports WHERE promise_id = ? LIMIT 1")) {
                    ps.setLong(1, promiseId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return false; }
                    }
                }
                switch (action) {
                    case "hide" -> {
                        update(c, "UPDATE promises SET is_hidden = TRUE WHERE promise_id = ?", promiseId);
                        closeReports(c, promiseId, "HIDDEN", adminId);
                    }
                    case "dismiss" -> closeReports(c, promiseId, "DISMISSED", adminId);
                    case "show" -> update(c, "UPDATE promises SET is_hidden = FALSE WHERE promise_id = ?", promiseId);
                    default -> { c.rollback(); return false; }
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private static void closeReports(Connection c, long promiseId, String state, long adminId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE reports SET state = ?, handled_by = ?, handled_at = NOW() "
                + "WHERE promise_id = ? AND state = 'OPEN'")) {
            ps.setString(1, state);
            ps.setLong(2, adminId);
            ps.setLong(3, promiseId);
            ps.executeUpdate();
        }
    }

    private static int update(Connection c, String sql, Object... args) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) ps.setObject(i + 1, args[i]);
            return ps.executeUpdate();
        }
    }

    // ───── F16 통계 ─────

    /** 템플릿(약속 종류)별 숫자. 직접 쓴 약속은 templateId 0, 이름 "직접 씀" */
    public record KindStat(String title, boolean active, int issued, int canceled, int received, int greeting) {
        /** 수령률: 보내기 취소를 뺀 것 중 받은 사람이 답한(약속·인사·사양) 비율 */
        public int receiveRate() { return pct(received, issued - canceled); }
        /** 인사로만: 답한 것 중 "인사로만 받기" 비율 */
        public int greetingRate() { return pct(greeting, received); }
    }

    public record Stats(int members, int promises, int openReports, Map<String, Integer> byStatus,
                        List<KindStat> kinds, int gulpedEver, int spitOut, List<int[]> last14) {
        /** 다시 꺼낸 비율: 한 번이라도 삼켜진 약속 중 그 뒤에 날짜를 잡은 비율 */
        public int spitRate() { return pct(spitOut, gulpedEver); }
        public int maxDay() { int m = 1; for (int[] d : last14) m = Math.max(m, d[1]); return m; }
    }

    static int pct(int a, int b) { return b <= 0 ? 0 : Math.round(a * 100f / b); }

    public Stats stats() throws SQLException {
        try (Connection c = Db.get()) {
            int members = one(c, "SELECT COUNT(*) FROM members");
            int promises = one(c, "SELECT COUNT(*) FROM promises");
            int openReports = one(c, "SELECT COUNT(*) FROM reports WHERE state = 'OPEN'");

            Map<String, Integer> byStatus = new LinkedHashMap<>();
            for (String s : new String[] {"PENDING", "ACTIVE", "DONE", "GREETING", "DECLINED", "CLOSED", "SETTLED", "CANCELED"}) byStatus.put(s, 0);
            try (PreparedStatement ps = c.prepareStatement("SELECT status, COUNT(*) FROM promises GROUP BY status");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) byStatus.put(rs.getString(1), rs.getInt(2));
            }

            // 받은 사람이 답함 = 약속(ACTIVE 이후 상태)·인사·사양
            String kindSql = "SELECT COALESCE(t.title, '직접 씀'), COALESCE(t.is_active, TRUE), COUNT(p.promise_id), "
                    + "COALESCE(SUM(p.status = 'CANCELED'), 0), "
                    + "COALESCE(SUM(p.status IN ('ACTIVE','DONE','CLOSED','SETTLED','GREETING','DECLINED')), 0), "
                    + "COALESCE(SUM(p.status = 'GREETING'), 0) "
                    + "FROM promise_templates t LEFT JOIN promises p ON p.template_id = t.template_id "
                    + "GROUP BY t.template_id, t.title, t.is_active, t.sort_order "
                    + "UNION ALL SELECT '직접 씀', TRUE, COUNT(*), COALESCE(SUM(status = 'CANCELED'), 0), "
                    + "COALESCE(SUM(status IN ('ACTIVE','DONE','CLOSED','SETTLED','GREETING','DECLINED')), 0), "
                    + "COALESCE(SUM(status = 'GREETING'), 0) FROM promises WHERE template_id IS NULL";
            List<KindStat> kinds = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(kindSql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    kinds.add(new KindStat(rs.getString(1), rs.getBoolean(2), rs.getInt(3), rs.getInt(4), rs.getInt(5), rs.getInt(6)));
                }
            }

            // 한 번이라도 삼켜진 약속: 받은 뒤 기준일(gulp_days)이 지나도록 날짜가 없었던 약속
            //  (지금 삼켜져 있음) 또는 (기준일이 지난 뒤에 날짜 잡기가 승인됨) 또는 (날짜 없이 기준일 뒤에 끝남)
            String spitWhere = "EXISTS (SELECT 1 FROM proposals x WHERE x.promise_id = p.promise_id AND x.type = 'EXTEND' "
                    + "AND x.state = 'APPROVED' AND x.decided_at >= p.accepted_at + INTERVAL p.gulp_days DAY)";
            int spitOut = one(c, "SELECT COUNT(*) FROM promises p WHERE p.accepted_at IS NOT NULL AND " + spitWhere);
            int gulpedEver = one(c, "SELECT COUNT(*) FROM promises p WHERE p.accepted_at IS NOT NULL AND ("
                    + "(p.status = 'ACTIVE' AND p.due_date IS NULL AND NOW() >= p.accepted_at + INTERVAL p.gulp_days DAY) "
                    + "OR (p.status IN ('DONE','CLOSED','SETTLED') AND p.due_date IS NULL AND p.closed_at >= p.accepted_at + INTERVAL p.gulp_days DAY) "
                    + "OR " + spitWhere + ")");

            // 최근 14일 날짜별 발행 수 (빈 날은 0)
            Map<String, Integer> perDay = new LinkedHashMap<>();
            try (PreparedStatement ps = c.prepareStatement("SELECT DATE(created_at), COUNT(*) FROM promises "
                    + "WHERE created_at >= CURDATE() - INTERVAL 13 DAY GROUP BY DATE(created_at)");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) perDay.put(rs.getDate(1).toString(), rs.getInt(2));
            }
            List<int[]> last14 = new ArrayList<>();
            java.time.LocalDate today = com.bolbbang.util.Kst.today();
            for (int i = 13; i >= 0; i--) {
                java.time.LocalDate d = today.minusDays(i);
                last14.add(new int[] {d.getDayOfMonth(), perDay.getOrDefault(d.toString(), 0), d.getMonthValue()});
            }
            return new Stats(members, promises, openReports, byStatus, kinds, gulpedEver, spitOut, last14);
        }
    }

    private static int one(Connection c, String sql) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // ───── F17 템플릿·기준일 ─────

    public record TemplateRow(int id, String kind, String title, String defaultText, int sortOrder, boolean active, int used) {}

    /** 꺼진 것까지 모든 템플릿, 순서대로 */
    public List<TemplateRow> templates() throws SQLException {
        String sql = "SELECT t.template_id, t.kind, t.title, t.default_text, t.sort_order, t.is_active, "
                + "(SELECT COUNT(*) FROM promises p WHERE p.template_id = t.template_id) "
                + "FROM promise_templates t ORDER BY t.sort_order, t.template_id";
        List<TemplateRow> out = new ArrayList<>();
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(new TemplateRow(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getInt(5), rs.getBoolean(6), rs.getInt(7)));
            }
        }
        return out;
    }

    public void addTemplate(String kind, String title, String defaultText) throws SQLException {
        try (Connection c = Db.get()) {
            update(c, "INSERT INTO promise_templates (kind, title, default_text, sort_order) "
                    + "SELECT ?, ?, ?, COALESCE(MAX(sort_order), 0) + 1 FROM promise_templates", kind, title, defaultText);
        }
    }

    /** 제목·기본 문구 고치기 (이미 발행된 약속 내용은 안 바뀜: 약속에는 발행 때 글이 따로 저장돼 있음) */
    public boolean editTemplate(int id, String title, String defaultText) throws SQLException {
        try (Connection c = Db.get()) {
            return update(c, "UPDATE promise_templates SET title = ?, default_text = ? WHERE template_id = ?", title, defaultText, id) == 1;
        }
    }

    /** 켜기/끄기. 끄면 발행 화면에서만 안 보이고, 이미 쓴 약속은 그대로 */
    public boolean toggleTemplate(int id) throws SQLException {
        try (Connection c = Db.get()) {
            return update(c, "UPDATE promise_templates SET is_active = NOT is_active WHERE template_id = ?", id) == 1;
        }
    }

    /** 순서 한 칸 위(-1)/아래(+1): 이웃과 자리를 바꿈. 순서 번호를 먼저 1,2,3…으로 정리해서 같은 번호 문제를 없앰 */
    public void moveTemplate(int id, int dir) throws SQLException {
        try (Connection c = Db.get()) {
            c.setAutoCommit(false);
            try {
                List<Integer> ids = new ArrayList<>();
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT template_id FROM promise_templates ORDER BY sort_order, template_id FOR UPDATE");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) ids.add(rs.getInt(1));
                }
                int i = ids.indexOf(id);
                int j = i + dir;
                if (i >= 0 && j >= 0 && j < ids.size()) {
                    ids.set(i, ids.get(j));
                    ids.set(j, id);
                }
                try (PreparedStatement ps = c.prepareStatement("UPDATE promise_templates SET sort_order = ? WHERE template_id = ?")) {
                    for (int k = 0; k < ids.size(); k++) {
                        ps.setInt(1, k + 1);
                        ps.setInt(2, ids.get(k));
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public Map<String, String> settings() throws SQLException {
        Map<String, String> out = new LinkedHashMap<>();
        try (Connection c = Db.get();
             PreparedStatement ps = c.prepareStatement("SELECT setting_key, setting_value, updated_at FROM settings ORDER BY setting_key");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.put(rs.getString(1), rs.getString(2));
                Timestamp t = rs.getTimestamp(3);
                if (t != null) out.put(rs.getString(1) + "_AT", t.toLocalDateTime().toString().replace('T', ' ').substring(0, 16));
            }
        }
        return out;
    }

    /** 기준일 바꾸기. 약속에는 발행 때 값이 복사돼 있어서 새로 보내는 약속부터 적용됨 */
    public void setSetting(String key, int value) throws SQLException {
        try (Connection c = Db.get()) {
            update(c, "INSERT INTO settings (setting_key, setting_value) VALUES (?, ?) "
                    + "ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value)", key, String.valueOf(value));
        }
    }
}
