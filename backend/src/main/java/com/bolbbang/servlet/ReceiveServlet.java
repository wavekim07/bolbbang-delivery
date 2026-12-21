package com.bolbbang.servlet;

import com.bolbbang.auth.Auth;
import com.bolbbang.promise.PromiseDao;
import com.bolbbang.promise.PromiseDao.Promise;
import com.bolbbang.promise.ReceiptView;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * 받는 사람이 앱 없이 여는 수령 페이지 (F6). 링크 코드가 열쇠라 로그인 없이 열림.
 *  GET  /r/{code}  W1(수령 대기) 또는 W2(받은 뒤) 화면
 *  POST /r/{code}  choice=ACTIVE|GREETING|DECLINED, name=닉네임 → 처리 뒤 같은 주소로 다시 보냄(새로고침 중복 방지)
 *  POST /r/{code}  answer=approve|reject, proposalId  → 보낸 사람의 제안에 받은 사람으로 답함 (F7, 비회원도)
 *  POST /r/{code}  report=사유  → 신고 (F7, 관리자가 W3에서 처리)
 */
@WebServlet("/r/*")
public class ReceiveServlet extends HttpServlet {
    private final PromiseDao promises = new PromiseDao();
    private final com.bolbbang.promise.ProposalDao proposals = new com.bolbbang.promise.ProposalDao();

    /** 카톡 미리보기 그림 주소에 쓸 공개 주소 (Vercel). 환경변수로 바꿀 수 있음 */
    private static String publicBase() {
        String v = System.getenv("PUBLIC_BASE_URL");
        return v == null || v.isBlank() ? "https://bolbbang-delivery.vercel.app" : v.strip();
    }

    private static String code(HttpServletRequest req) {
        String path = req.getPathInfo();
        String code = (path == null) ? "" : path.substring(1);
        // 코드는 영문·숫자 22자만 (화면·SQL로 가기 전에 거름)
        return code.matches("[A-Za-z0-9]{22}") ? code : null;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String code = code(req);
        if (code == null) {
            notFound(req, resp);
            return;
        }
        try {
            Promise p = promises.findByCode(code);
            if (p == null || p.hidden()) {
                notFound(req, resp);
                return;
            }
            render(req, resp, p, null);
        } catch (SQLException e) {
            log("수령 페이지 DB 오류", e);
            resp.sendError(500);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String code = code(req);
        if (code == null) {
            notFound(req, resp);
            return;
        }
        if (req.getParameter("answer") != null || req.getParameter("report") != null) {
            other(req, resp, code);
            return;
        }
        String choice = req.getParameter("choice");
        if (!"ACTIVE".equals(choice) && !"GREETING".equals(choice) && !"DECLINED".equals(choice)) {
            resp.sendError(400);
            return;
        }
        try {
            Promise p = promises.findByCode(code);
            if (p == null || p.hidden()) {
                notFound(req, resp);
                return;
            }
            Long me = Auth.memberId(req);
            if (me != null && me == p.issuerId()) {
                resp.setStatus(400);
                render(req, resp, p, "내가 보낸 영수증은 받을 수 없어요. 상대에게 링크를 보내 주세요");
                return;
            }
            // 이미 처리됐거나 반송된 경우 false → 그냥 현재 상태 화면으로
            boolean ok = promises.receive(code, choice, me);
            // 방금 받은 경우에만 축하 연출(도토리)을 한 번 보여 주려고 표시를 붙임
            resp.sendRedirect(req.getContextPath() + "/r/" + code + (ok ? "?just=1" : ""));
        } catch (SQLException e) {
            log("수령 처리 DB 오류", e);
            resp.sendError(500);
        }
    }

    /** 제안 답하기·신고 */
    private void other(HttpServletRequest req, HttpServletResponse resp, String code) throws ServletException, IOException {
        try {
            Promise p = promises.findByCode(code);
            if (p == null || p.hidden()) {
                notFound(req, resp);
                return;
            }
            Long me = Auth.memberId(req);
            if (req.getParameter("report") != null) {
                String reason = req.getParameter("report").strip();
                if (!java.util.Set.of("불쾌한 표현", "모르는 사람", "스팸·광고", "기타").contains(reason)) {
                    resp.sendError(400);
                    return;
                }
                // 같은 브라우저에서 같은 영수증을 두 번 신고하면 다시 저장하지 않음
                jakarta.servlet.http.HttpSession ses = req.getSession(true);
                String key = "reported:" + p.id();
                if (ses.getAttribute(key) == null) {
                    promises.report(p.id(), me, reason);
                    ses.setAttribute(key, Boolean.TRUE);
                }
                resp.sendRedirect(req.getContextPath() + "/r/" + code + "?reported=1");
                return;
            }
            if (me != null && me == p.issuerId()) {
                resp.setStatus(400);
                render(req, resp, p, "보낸 사람은 앱에서 답해 주세요");
                return;
            }
            long pid;
            try {
                pid = Long.parseLong(req.getParameter("proposalId"));
            } catch (NumberFormatException e) {
                resp.sendError(400);
                return;
            }
            String answer = req.getParameter("answer");
            if (!"approve".equals(answer) && !"reject".equals(answer)) {
                resp.sendError(400);
                return;
            }
            // 퉁치기는 회원끼리 앱에서만 답함 (링크로는 안 받음)
            var wt = proposals.waiting(p.id());
            if (wt != null && wt.id() == pid && "SETTLE".equals(wt.type())) {
                resp.setStatus(400);
                render(req, resp, p, "퉁치기는 앱의 잔고에서 답해 주세요");
                return;
            }
            // 링크를 가진 사람 = 받은 사람 쪽. 로그인한 그 회원이면 회원으로, 아니면 받은 사람 이름으로 기록
            Long memberId = me != null && me.equals(p.receiverId()) ? me : null;
            var actor = new com.bolbbang.promise.ProposalDao.Actor(
                    com.bolbbang.promise.ProposalDao.Side.RECEIVER, memberId, memberId == null ? p.receiverName() : null);
            var result = proposals.decide(p.id(), pid, actor, "approve".equals(answer));
            String flag = result != com.bolbbang.promise.ProposalDao.Result.OK ? "stale"
                    : "approve".equals(answer) ? "approved" : "rejected";
            resp.sendRedirect(req.getContextPath() + "/r/" + code + "?answered=" + flag);
        } catch (SQLException e) {
            log("수령 페이지 처리 DB 오류", e);
            resp.sendError(500);
        }
    }

    private void render(HttpServletRequest req, HttpServletResponse resp, Promise p, String error)
            throws ServletException, IOException {
        Map<String, Object> view = ReceiptView.of(p);
        Long me = Auth.memberId(req);
        req.setAttribute("r", view);
        try {
            com.bolbbang.promise.ProposalDao.Waiting w = proposals.waiting(p.id());
            if (w != null) {
                Map<String, Object> wv = new java.util.HashMap<>();
                wv.put("id", w.id());
                wv.put("byIssuer", w.proposerSide() == com.bolbbang.promise.ProposalDao.Side.ISSUER);
                wv.put("proposerName", w.proposerName());
                wv.put("text", switch (w.type()) {
                    case "EXTEND" -> "날짜를 " + ReceiptView.date(w.newDueDate()) + "로 바꾸기";
                    case "DONE" -> "약속 지켰어요";
                    case "SETTLE" -> "‘" + w.partnerContent() + "’ 영수증과 퉁치기";
                    default -> "이번 약속 끝내기";
                });
                wv.put("app", "SETTLE".equals(w.type())); // 퉁치기는 회원끼리라 앱에서 답함
                wv.put("memo", w.memo());
                req.setAttribute("w", wv);
            }
        } catch (SQLException e) {
            log("제안 조회 실패", e);
        }
        req.setAttribute("code", p.code());
        req.setAttribute("error", error);
        req.setAttribute("mine", me != null && me == p.issuerId());
        req.setAttribute("base", publicBase());
        resp.setHeader("Referrer-Policy", "no-referrer"); // 링크 코드가 다른 사이트로 새지 않게
        resp.setHeader("X-Robots-Tag", "noindex");
        req.getRequestDispatcher("/WEB-INF/views/receive.jsp").forward(req, resp);
    }

    private void notFound(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setStatus(404);
        req.setAttribute("base", publicBase());
        req.getRequestDispatcher("/WEB-INF/views/receive_notfound.jsp").forward(req, resp);
    }
}
