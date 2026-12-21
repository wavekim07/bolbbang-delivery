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
 *  POST /api/promises/{id}/hide    삼켜버린 영수증 조용히 닫기 (F11, 내 화면에서만)
 *  POST /api/promises/{id}/proposals                     제안 (F10) {type: DONE|EXTEND|CLOSE, newDueDate?, memo?}
 *  POST /api/promises/{id}/proposals/{pid}/approve|reject|withdraw
 */
@WebServlet(urlPatterns = {"/api/promises", "/api/promises/*"})
public class PromiseServlet extends HttpServlet {
    private static final Pattern ID = Pattern.compile("/(\\d{1,18})(/cancel)?");
    private static final Pattern HIDE = Pattern.compile("/(\\d{1,18})/hide");
    private static final Pattern PROPOSE = Pattern.compile("/(\\d{1,18})/proposals");
    private static final Pattern DECIDE = Pattern.compile("/(\\d{1,18})/proposals/(\\d{1,18})/(approve|reject|withdraw)");
    private final PromiseDao promises = new PromiseDao();
    private final com.bolbbang.promise.ProposalDao proposals = new com.bolbbang.promise.ProposalDao();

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
                java.util.Set<Long> toAnswer = promises.toAnswerIds(me);
                for (com.bolbbang.promise.Inbox.Item i : com.bolbbang.promise.Inbox.build(promises.listMine(me), Kst.now())) {
                    Map<String, Object> v = com.bolbbang.promise.Inbox.view(i, me);
                    v.put("toAnswer", toAnswer.contains(i.p().id())); // 상대 제안에 내가 답할 차례
                    out.add(v);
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
            // 관리자가 숨긴 영수증은 당사자에게도 열지 않음 (12-21 냉정 검토)
            if (p == null || p.hidden() || (p.issuerId() != me && !me.equals(p.receiverId()))) {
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
            // S7 삼켜버렸어요 안내용: 받은 날과 볼 속에 있던 날 수
            if (p.acceptedAt() != null) {
                out.put("acceptedLabel", com.bolbbang.promise.ReceiptView.date(p.acceptedAt().toLocalDate()));
                out.put("days", java.time.temporal.ChronoUnit.DAYS.between(p.acceptedAt().toLocalDate(), Kst.now().toLocalDate()));
            }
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
            com.bolbbang.promise.ProposalDao.Waiting w = proposals.waiting(p.id());
            com.bolbbang.promise.ProposalDao.Side mySide = iIssued ? com.bolbbang.promise.ProposalDao.Side.ISSUER
                    : com.bolbbang.promise.ProposalDao.Side.RECEIVER;
            if (w != null) {
                Map<String, Object> wv = new LinkedHashMap<>();
                wv.put("id", w.id());
                wv.put("promiseId", w.promiseId()); // 퉁치기는 상대 영수증에 걸려 있을 수 있어서 답할 주소에 씀
                wv.put("type", w.type());
                wv.put("newDueLabel", com.bolbbang.promise.ReceiptView.date(w.newDueDate()));
                wv.put("memo", w.memo());
                wv.put("proposerName", w.proposerName());
                wv.put("partnerId", w.partnerId());
                wv.put("partnerContent", w.partnerContent());
                // 회원이 한 제안은 회원 번호로, 비회원 제안은 자리(보낸 쪽/받은 쪽)로 내 제안인지 판단
                wv.put("mine", w.proposerId() != null ? w.proposerId().equals(me) : w.proposerSide() == mySide);
                out.put("waiting", wv);
            } else {
                out.put("waiting", null);
            }
            out.put("canPropose", "ACTIVE".equals(p.status()) && w == null);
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
            Matcher pm = PROPOSE.matcher(path);
            if (pm.matches()) {
                propose(req, resp, me, Long.parseLong(pm.group(1)));
                return;
            }
            Matcher dm = DECIDE.matcher(path);
            if (dm.matches()) {
                decide(resp, me, Long.parseLong(dm.group(1)), Long.parseLong(dm.group(2)), dm.group(3));
                return;
            }
            Matcher hm = HIDE.matcher(path);
            if (hm.matches()) {
                if (promises.hideGulped(Long.parseLong(hm.group(1)), me)) {
                    Json.send(resp, 200, Msg.of("내 영수증함에서만 조용히 닫았어요"));
                } else {
                    Json.send(resp, 409, Msg.of("삼켜버린 영수증만 조용히 닫을 수 있어요"));
                }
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

    /** 내가 이 약속의 어느 쪽인지. 둘 다 아니면 null */
    private static com.bolbbang.promise.ProposalDao.Actor actor(Promise p, long me) {
        if (p.issuerId() == me) return new com.bolbbang.promise.ProposalDao.Actor(com.bolbbang.promise.ProposalDao.Side.ISSUER, me, null);
        if (Long.valueOf(me).equals(p.receiverId())) return new com.bolbbang.promise.ProposalDao.Actor(com.bolbbang.promise.ProposalDao.Side.RECEIVER, me, null);
        return null;
    }

    private void propose(HttpServletRequest req, HttpServletResponse resp, long me, long id) throws IOException, SQLException {
        JsonObject body = Body.read(req);
        if (body == null) {
            Json.send(resp, 400, Msg.of("요청 형식이 맞지 않아요"));
            return;
        }
        Promise p = promises.find(id);
        com.bolbbang.promise.ProposalDao.Actor a = p == null ? null : actor(p, me);
        if (a == null) {
            Json.send(resp, 404, Msg.of("영수증을 찾을 수 없어요"));
            return;
        }
        String type = Body.str(body, "type");
        String memo = Body.str(body, "memo");
        String dueRaw = Body.str(body, "newDueDate");
        String err = com.bolbbang.promise.ProposalRules.check(type, dueRaw, p.dueDate(), memo, Kst.today());
        if (err != null) {
            Json.send(resp, 400, Msg.of(err));
            return;
        }
        com.bolbbang.promise.ProposalDao.Result r;
        if ("SETTLE".equals(type)) {
            // 퉁치기 (F18): 맞바꿀 상대 영수증 번호가 필요하고, 같은 두 사람·반대 방향인지 먼저 확인
            Promise partner = null;
            if (body.has("partnerId") && body.get("partnerId").isJsonPrimitive()) {
                try { partner = promises.find(body.get("partnerId").getAsLong()); } catch (NumberFormatException ignore) { }
            }
            String why = com.bolbbang.promise.Ledger.settleError(p, partner, me);
            if (why != null) {
                Json.send(resp, 400, Msg.of(why));
                return;
            }
            r = proposals.proposeSettle(id, partner.id(), a, memo == null || memo.isEmpty() ? null : memo);
        } else {
            java.time.LocalDate newDue = "EXTEND".equals(type) ? java.time.LocalDate.parse(dueRaw) : null;
            r = proposals.propose(id, a, type, newDue, memo == null || memo.isEmpty() ? null : memo);
        }
        switch (r) {
            case OK -> Json.send(resp, 201, Msg.of("제안을 보냈어요. 상대가 수락하면 바뀌어요"));
            case WAITING_EXISTS -> Json.send(resp, 409, Msg.of("이미 기다리는 제안이 있어요. 답을 받거나 철회한 뒤 다시 해 주세요"));
            case NOT_ACTIVE -> Json.send(resp, 409, Msg.of("진행 중인 약속에만 제안할 수 있어요"));
            default -> Json.send(resp, 404, Msg.of("영수증을 찾을 수 없어요"));
        }
    }

    private void decide(HttpServletResponse resp, long me, long id, long pid, String what) throws IOException, SQLException {
        Promise p = promises.find(id);
        com.bolbbang.promise.ProposalDao.Actor a = p == null ? null : actor(p, me);
        if (a == null) {
            Json.send(resp, 404, Msg.of("영수증을 찾을 수 없어요"));
            return;
        }
        var r = "withdraw".equals(what) ? proposals.withdraw(id, pid, a) : proposals.decide(id, pid, a, "approve".equals(what));
        switch (r) {
            case OK -> Json.send(resp, 200, Msg.of(switch (what) {
                case "approve" -> "수락했어요";
                case "reject" -> "거절했어요";
                default -> "제안을 철회했어요";
            }));
            case NOT_ALLOWED -> Json.send(resp, 403, Msg.of("withdraw".equals(what) ? "내가 한 제안만 철회할 수 있어요" : "상대가 한 제안만 수락·거절할 수 있어요"));
            case NOT_ACTIVE -> Json.send(resp, 409, Msg.of("이미 끝난 약속이에요"));
            default -> Json.send(resp, 409, Msg.of("이미 처리된 제안이에요"));
        }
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
