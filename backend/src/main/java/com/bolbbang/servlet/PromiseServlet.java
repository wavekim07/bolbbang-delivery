package com.bolbbang.servlet;

import com.bolbbang.auth.Auth;
import com.bolbbang.promise.PromiseDao;
import com.bolbbang.promise.PromiseDao.NewPromise;
import com.bolbbang.promise.PromiseDao.Promise;
import com.bolbbang.promise.PromiseRules;
import com.bolbbang.util.Body;
import com.bolbbang.util.Json;
import com.bolbbang.util.Kst;
import com.bolbbang.util.Msg;
import com.google.gson.JsonObject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 약속 영수증 REST API (로그인 필요)
 *  GET  /api/promises              영수증함 (F8): 보낸 것+받은 것, 상태 계산·정렬
 *  POST /api/promises              발행 (F3)          → 201 + 영수증
 *  GET  /api/promises/{id}         영수증 하나 (S5·S6) → 보낸 사람·받은 사람만
 *  POST /api/promises/{id}/cancel  수령 전 보내기 취소 (F5)
 */
@WebServlet(urlPatterns = {"/api/promises", "/api/promises/*"})
public class PromiseServlet extends HttpServlet {
    private static final Pattern ID = Pattern.compile("/(\\d{1,18})(/cancel)?");
    private final PromiseDao promises = new PromiseDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long me = Auth.memberId(req);
        if (me == null) {
            Json.send(resp, 401, Msg.of("로그인이 필요해요"));
            return;
        }
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        if (path.isEmpty() || "/".equals(path)) {
            try {
                java.util.List<Map<String, Object>> out = new java.util.ArrayList<>();
                for (com.bolbbang.promise.Inbox.Item i : com.bolbbang.promise.Inbox.build(promises.listMine(me), Kst.now())) {
                    out.add(com.bolbbang.promise.Inbox.view(i, me));
                }
                Json.send(resp, 200, out);
            } catch (SQLException e) {
                fail(resp, e);
            }
            return;
        }
        Matcher m = ID.matcher(path);
        if (!m.matches() || m.group(2) != null) {
            Json.send(resp, 404, Msg.of("없는 주소예요"));
            return;
        }
        try {
            Promise p = promises.find(Long.parseLong(m.group(1)));
            // 남의 영수증은 있는지조차 알려 주지 않음 (404로 같게 답함)
            if (p == null || (p.issuerId() != me && !me.equals(p.receiverId()))) {
                Json.send(resp, 404, Msg.of("영수증을 찾을 수 없어요"));
                return;
            }
            Map<String, Object> out = view(p, me);
            // 상세(S6)용: 화면 상태, 내 입장, 이력
            out.put("state", com.bolbbang.promise.ReceiptView.state(p, Kst.now()));
            boolean iIssued = p.issuerId() == me;
            out.put("other", iIssued ? p.receiverName() : p.issuerName());
            out.put("iGive", "GIVE".equals(p.direction()) == iIssued);
            out.put("dueLabel", com.bolbbang.promise.ReceiptView.date(p.dueDate()));
            java.util.List<Map<String, Object>> events = new java.util.ArrayList<>();
            for (PromiseDao.Event e : promises.events(p.id())) {
                Map<String, Object> ev = new LinkedHashMap<>();
                ev.put("at", e.at().format(DateTimeFormatter.ofPattern("MM/dd HH:mm")));
                ev.put("actor", e.actor());
                ev.put("action", e.action());
                ev.put("memo", e.memo());
                events.add(ev);
            }
            out.put("events", events);
            Json.send(resp, 200, out);
        } catch (SQLException e) {
            fail(resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long me = Auth.memberId(req);
        if (me == null) {
            Json.send(resp, 401, Msg.of("로그인이 필요해요"));
            return;
        }
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        try {
            if (path.isEmpty() || "/".equals(path)) {
                issue(req, resp, me);
                return;
            }
            Matcher m = ID.matcher(path);
            if (m.matches() && m.group(2) != null) {
                if (promises.cancel(Long.parseLong(m.group(1)), me)) {
                    Json.send(resp, 200, Msg.of("보내기를 취소했어요"));
                } else {
                    Json.send(resp, 409, Msg.of("이미 받았거나 취소할 수 없는 영수증이에요"));
                }
                return;
            }
            Json.send(resp, 404, Msg.of("없는 주소예요"));
        } catch (SQLException e) {
            fail(resp, e);
        }
    }

    private void issue(HttpServletRequest req, HttpServletResponse resp, long me) throws IOException, SQLException {
        JsonObject body = Body.read(req);
        if (body == null) {
            Json.send(resp, 400, Msg.of("요청 형식이 맞지 않아요"));
            return;
        }
        String direction = Body.str(body, "direction");
        String receiverName = Body.str(body, "receiverName");
        String content = Body.str(body, "content");
        String dueRaw = Body.str(body, "dueDate");
        String placeNote = Body.str(body, "placeNote");
        Integer templateId = null;
        if (body.has("templateId") && !body.get("templateId").isJsonNull()) {
            try {
                templateId = body.get("templateId").getAsInt();
            } catch (RuntimeException e) {
                Json.send(resp, 400, Msg.of("약속 종류가 맞지 않아요"));
                return;
            }
        }
        LocalDate today = Kst.today();
        String err = first(PromiseRules.checkDirection(direction), PromiseRules.checkReceiverName(receiverName),
                PromiseRules.checkContent(content), PromiseRules.checkDueDate(dueRaw, today),
                PromiseRules.checkPlaceNote(placeNote));
        if (err != null) {
            Json.send(resp, 400, Msg.of(err));
            return;
        }
        LocalDate due = (dueRaw == null || dueRaw.isEmpty()) ? null : LocalDate.parse(dueRaw);
        String note = (placeNote == null || placeNote.isEmpty()) ? null : placeNote;
        Promise p = promises.issue(new NewPromise(me, direction, templateId, receiverName, content, due, note));
        if (p == null) {
            Json.send(resp, 400, Msg.of("지금은 쓸 수 없는 약속 종류예요"));
            return;
        }
        Json.send(resp, 201, view(p, me));
    }

    /** 화면에 보낼 모양. 상태 라벨은 계산해서 붙임 (저장하지 않음) */
    static Map<String, Object> view(Promise p, long me) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", p.id());
        out.put("no", p.createdAt().format(DateTimeFormatter.ofPattern("yyyy-MMdd")) + "-" + String.format("%04d", p.id() % 10000));
        out.put("mine", p.issuerId() == me);
        out.put("issuerName", p.issuerName());
        out.put("receiverName", p.receiverName());
        out.put("direction", p.direction());
        out.put("templateKind", p.templateKind());
        out.put("content", p.content());
        out.put("dueDate", p.dueDate() == null ? null : p.dueDate().toString());
        out.put("placeNote", p.placeNote());
        out.put("status", p.status());
        out.put("returned", "PENDING".equals(p.status())
                && Kst.now().isAfter(p.createdAt().plusDays(p.returnDays())));
        out.put("stampWord", com.bolbbang.promise.ReceiptView.stampWord(p, Kst.now()));
        out.put("stampDate", com.bolbbang.promise.ReceiptView.stampDate(p));
        out.put("createdAt", p.createdAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        // 링크 코드는 보낸 사람에게만 (다시 공유용)
        if (p.issuerId() == me) out.put("code", p.code());
        return out;
    }

    private static String first(String... errs) {
        for (String e : errs) if (e != null) return e;
        return null;
    }

    private void fail(HttpServletResponse resp, SQLException e) throws IOException {
        log("약속 처리 중 DB 오류", e);
        Json.send(resp, 500, Msg.of("잠시 후 다시 시도해 주세요"));
    }
}
