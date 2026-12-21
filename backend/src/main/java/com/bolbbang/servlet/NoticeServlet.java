package com.bolbbang.servlet;

import com.bolbbang.auth.Auth;
import com.bolbbang.util.Db;
import com.bolbbang.util.Json;
import com.bolbbang.util.Msg;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 앱 안 알림함 (12-21, 파도김 제안). 따로 알림을 저장하지 않고, 내 영수증의 이력(promise_events) 중
 * "상대가 한 일"을 최근 30일·30개까지 보여 줌. 읽은 시각만 notice_seen 에 저장.
 *  GET  /api/notices       { unread, items:[{promiseId, content, who, action, text, memo, at, unread}] }
 *  POST /api/notices/seen  지금까지 읽음
 * 폰 푸시·문자는 아님(앱을 열어야 보임) → 보고서 한계.
 */
@WebServlet(urlPatterns = {"/api/notices", "/api/notices/seen"})
public class NoticeServlet extends HttpServlet {

    static String text(String action) {
        return switch (action) {
            case "ISSUE" -> "영수증을 보냈어요";
            case "ACCEPT" -> "받아서 약속이 됐어요";
            case "GREET" -> "인사로만 받았어요";
            case "DECLINE" -> "이번엔 받지 않았어요";
            case "CANCEL" -> "보내기를 취소했어요";
            case "PROPOSE_DONE" -> "지켰다고 알렸어요. 확인해 주세요";
            case "PROPOSE_EXTEND" -> "날짜를 바꾸자고 했어요";
            case "PROPOSE_CLOSE" -> "이번 약속을 끝내자고 했어요";
            case "PROPOSE_SETTLE" -> "서로 퉁치자고 했어요";
            case "APPROVE" -> "제안을 수락했어요";
            case "REJECT" -> "제안을 거절했어요";
            case "WITHDRAW" -> "제안을 철회했어요";
            case "SETTLE" -> "퉁치기를 수락했어요";
            default -> "영수증에 무언가 했어요";
        };
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long me = Auth.memberId(req);
        if (me == null) {
            Json.send(resp, 401, Msg.of("로그인이 필요해요"));
            return;
        }
        // 내 영수증(보냈거나 받은 것, 숨김·내가 닫은 것 제외)의 이력 중 내가 하지 않은 것
        String sql = "SELECT e.promise_id, p.content, COALESCE(m.nickname, e.actor_name), e.action, e.memo, e.created_at, "
                + "(s.seen_at IS NULL OR e.created_at > s.seen_at) AS unread "
                + "FROM promise_events e JOIN promises p ON p.promise_id = e.promise_id "
                + "LEFT JOIN members m ON m.member_id = e.member_id "
                + "LEFT JOIN notice_seen s ON s.member_id = ? "
                + "LEFT JOIN member_promise_views v ON v.promise_id = p.promise_id AND v.member_id = ? "
                + "WHERE (p.issuer_id = ? OR p.receiver_id = ?) AND p.is_hidden = FALSE AND v.member_id IS NULL "
                + "AND (e.member_id IS NULL OR e.member_id <> ?) AND e.created_at >= NOW() - INTERVAL 30 DAY "
                + "ORDER BY e.created_at DESC, e.event_id DESC LIMIT 30";
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= 5; i++) ps.setLong(i, me);
            List<Map<String, Object>> items = new ArrayList<>();
            int unread = 0;
            DateTimeFormatter f = DateTimeFormatter.ofPattern("MM/dd HH:mm");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> it = new LinkedHashMap<>();
                    it.put("promiseId", rs.getLong(1));
                    it.put("content", rs.getString(2));
                    it.put("who", rs.getString(3));
                    it.put("action", rs.getString(4));
                    it.put("text", text(rs.getString(4)));
                    it.put("memo", rs.getString(5));
                    Timestamp t = rs.getTimestamp(6);
                    it.put("at", t.toLocalDateTime().format(f));
                    boolean u = rs.getBoolean(7);
                    it.put("unread", u);
                    if (u) unread++;
                    items.add(it);
                }
            }
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("unread", unread);
            out.put("items", items);
            Json.send(resp, 200, out);
        } catch (SQLException e) {
            log("알림 조회 DB 오류", e);
            Json.send(resp, 500, Msg.of("잠시 후 다시 시도해 주세요"));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long me = Auth.memberId(req);
        if (me == null) {
            Json.send(resp, 401, Msg.of("로그인이 필요해요"));
            return;
        }
        if (!"/api/notices/seen".equals(req.getServletPath())) {
            Json.send(resp, 404, Msg.of("없는 주소예요"));
            return;
        }
        try (Connection c = Db.get(); PreparedStatement ps = c.prepareStatement(
                "INSERT INTO notice_seen (member_id, seen_at) VALUES (?, NOW()) ON DUPLICATE KEY UPDATE seen_at = NOW()")) {
            ps.setLong(1, me);
            ps.executeUpdate();
            resp.setStatus(204);
        } catch (SQLException e) {
            log("알림 읽음 DB 오류", e);
            Json.send(resp, 500, Msg.of("잠시 후 다시 시도해 주세요"));
        }
    }

}
