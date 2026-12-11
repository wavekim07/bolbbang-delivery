package com.bolbbang.servlet;

import com.bolbbang.auth.Auth;
import com.bolbbang.auth.MemberRules;
import com.bolbbang.promise.PromiseDao;
import com.bolbbang.promise.PromiseDao.Promise;
import com.bolbbang.promise.ReceiptView;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

/**
 * 받는 사람이 앱 없이 여는 수령 페이지 (F6). 링크 코드가 열쇠라 로그인 없이 열림.
 *  GET  /r/{code}  W1(수령 대기) 또는 W2(받은 뒤) 화면
 *  POST /r/{code}  choice=ACTIVE|GREETING|DECLINED, name=닉네임 → 처리 뒤 같은 주소로 다시 보냄(새로고침 중복 방지)
 */
@WebServlet("/r/*")
public class ReceiveServlet extends HttpServlet {
    private final PromiseDao promises = new PromiseDao();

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
        String choice = req.getParameter("choice");
        if (!"ACTIVE".equals(choice) && !"GREETING".equals(choice) && !"DECLINED".equals(choice)) {
            resp.sendError(400);
            return;
        }
        String name = req.getParameter("name") == null ? "" : req.getParameter("name").strip();
        try {
            Promise p = promises.findByCode(code);
            if (p == null || p.hidden()) {
                notFound(req, resp);
                return;
            }
            String err = MemberRules.checkNickname(name);
            if (err != null) {
                resp.setStatus(400);
                render(req, resp, p, err);
                return;
            }
            Long me = Auth.memberId(req);
            if (me != null && me == p.issuerId()) {
                resp.setStatus(400);
                render(req, resp, p, "내가 보낸 영수증은 받을 수 없어요. 상대에게 링크를 보내 주세요");
                return;
            }
            // 이미 처리됐거나 반송된 경우 false → 그냥 현재 상태 화면으로
            promises.receive(code, choice, me, name);
            resp.sendRedirect(req.getContextPath() + "/r/" + code);
        } catch (SQLException e) {
            log("수령 처리 DB 오류", e);
            resp.sendError(500);
        }
    }

    private void render(HttpServletRequest req, HttpServletResponse resp, Promise p, String error)
            throws ServletException, IOException {
        Map<String, Object> view = ReceiptView.of(p);
        Long me = Auth.memberId(req);
        HttpSession s = req.getSession(false);
        req.setAttribute("r", view);
        req.setAttribute("code", p.code());
        req.setAttribute("error", error);
        req.setAttribute("mine", me != null && me == p.issuerId());
        req.setAttribute("myNickname", s == null ? "" : s.getAttribute(Auth.NICKNAME));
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
