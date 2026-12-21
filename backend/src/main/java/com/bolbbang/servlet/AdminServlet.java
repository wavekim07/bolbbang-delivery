package com.bolbbang.servlet;

import com.bolbbang.auth.Auth;
import com.bolbbang.dao.AdminDao;
import com.bolbbang.dao.MemberDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Base64;
import java.util.Map;

/**
 * W3 관리자 화면 (F15 신고 처리, F16 통계, F17 템플릿·기준일). ADMIN 회원만.
 *  GET  /admin/reports | /admin/stats | /admin/settings  화면
 *  POST /admin/reports   promiseId, action=hide|dismiss|show
 *  POST /admin/settings  op=days|add|edit|toggle|move
 * 처리 뒤에는 같은 화면으로 다시 보냄(새로고침해도 두 번 처리되지 않게). 모든 POST는 CSRF 토큰 확인.
 */
@WebServlet("/admin/*")
public class AdminServlet extends HttpServlet {
    private final AdminDao admin = new AdminDao();
    private final MemberDao members = new MemberDao();

    /** 발행 화면 그림과 맞춘 약속 종류 코드 (화면 React kinds.js 와 같은 목록) */
    static final Map<String, String> KINDS = new java.util.LinkedHashMap<>();
    static {
        KINDS.put("MEAL", "🍖 밥");
        KINDS.put("DRINK", "☕ 커피·술");
        KINDS.put("DO", "🙋 내가 할게");
        KINDS.put("GIFT", "🎁 선물");
        KINDS.put("PLAY", "🎮 놀기");
        KINDS.put("RIDE", "🚗 태워 주기");
        KINDS.put("ETC", "✏️ 기타");
    }

    private static final String[] TABS = {"reports", "stats", "settings"};
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String tab = tab(req);
        if (tab == null) {
            resp.sendRedirect(req.getContextPath() + "/admin/reports");
            return;
        }
        Long me = gate(req, resp, tab);
        if (me == null) return;
        try {
            req.setAttribute("tab", tab);
            req.setAttribute("csrf", csrf(req.getSession(true)));
            req.setAttribute("done", req.getParameter("done"));
            req.setAttribute("err", req.getParameter("err"));
            switch (tab) {
                case "reports" -> req.setAttribute("reported", admin.reported());
                case "stats" -> req.setAttribute("s", admin.stats());
                default -> {
                    req.setAttribute("templates", admin.templates());
                    req.setAttribute("settings", admin.settings());
                    req.setAttribute("kinds", KINDS);
                }
            }
            resp.setHeader("Cache-Control", "no-store");
            req.getRequestDispatcher("/WEB-INF/views/admin.jsp").forward(req, resp);
        } catch (SQLException e) {
            log("관리자 화면 DB 오류", e);
            resp.sendError(500);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String tab = tab(req);
        if (tab == null || "stats".equals(tab)) {
            resp.sendError(404);
            return;
        }
        Long me = gate(req, resp, tab);
        if (me == null) return;
        HttpSession s = req.getSession(false);
        String token = s == null ? null : (String) s.getAttribute("csrf");
        if (token == null || !token.equals(req.getParameter("csrf"))) {
            resp.sendError(403, "페이지를 새로고침한 뒤 다시 시도해 주세요");
            return;
        }
        String back = req.getContextPath() + "/admin/" + tab;
        try {
            String result = "reports".equals(tab) ? reports(req, me) : settings(req);
            resp.sendRedirect(back + "?" + result);
        } catch (SQLException e) {
            log("관리자 처리 DB 오류", e);
            resp.sendError(500);
        }
    }

    private String reports(HttpServletRequest req, long me) throws SQLException {
        Long id = num(req.getParameter("promiseId"));
        String action = req.getParameter("action");
        if (id == null || action == null) return "err=bad";
        return admin.handle(id, action, me) ? "done=" + action : "err=bad";
    }

    private String settings(HttpServletRequest req) throws SQLException {
        String op = String.valueOf(req.getParameter("op"));
        switch (op) {
            case "days" -> {
                Long gulp = num(req.getParameter("gulp"));
                Long ret = num(req.getParameter("ret"));
                if (gulp == null || gulp < 1 || gulp > 365 || ret == null || ret < 1 || ret > 30) return "err=days";
                admin.setSetting("GULP_DAYS", gulp.intValue());
                admin.setSetting("RETURN_DAYS", ret.intValue());
                return "done=days";
            }
            case "add", "edit" -> {
                String title = trim(req.getParameter("title"));
                String text = trim(req.getParameter("text"));
                if (title.isEmpty() || title.length() > 30 || text.length() > 100) return "err=template";
                if ("add".equals(op)) {
                    String kind = req.getParameter("kind");
                    if (!KINDS.containsKey(kind)) return "err=template";
                    admin.addTemplate(kind, title, text);
                    return "done=add";
                }
                Long id = num(req.getParameter("id"));
                return id != null && admin.editTemplate(id.intValue(), title, text) ? "done=edit" : "err=template";
            }
            case "toggle" -> {
                Long id = num(req.getParameter("id"));
                return id != null && admin.toggleTemplate(id.intValue()) ? "done=toggle" : "err=template";
            }
            case "demo" -> {
                // 체험 계정 되돌리기: 확인 칸에 "되돌리기"를 적어야 실행 (실수로 누름 방지)
                if (!"되돌리기".equals(trim(req.getParameter("confirm")))) return "err=demo";
                try (java.sql.Connection c = com.bolbbang.util.Db.get()) {
                    int n = com.bolbbang.util.DemoSeeder.reset(c);
                    return n < 0 ? "err=nodemo" : "done=demo";
                }
            }
            case "move" -> {
                Long id = num(req.getParameter("id"));
                String dir = req.getParameter("dir");
                if (id == null || !("up".equals(dir) || "down".equals(dir))) return "err=template";
                admin.moveTemplate(id.intValue(), "up".equals(dir) ? -1 : 1);
                return "done=move";
            }
            default -> {
                return "err=bad";
            }
        }
    }

    /** 로그인·관리자 확인. 통과하면 회원 번호, 아니면 안내 화면을 보여 주고 null */
    private Long gate(HttpServletRequest req, HttpServletResponse resp, String tab) throws ServletException, IOException {
        Long me = Auth.memberId(req);
        try {
            MemberDao.Member m = me == null ? null : members.find(me);
            if (m != null && "ADMIN".equals(m.role())) {
                req.setAttribute("adminName", m.nickname());
                return me;
            }
            resp.setStatus(m == null ? 401 : 403);
            req.setAttribute("gate", m == null ? "login" : "forbidden");
            req.setAttribute("next", "/admin/" + tab);
            resp.setHeader("Cache-Control", "no-store");
            req.getRequestDispatcher("/WEB-INF/views/admin_gate.jsp").forward(req, resp);
            return null;
        } catch (SQLException e) {
            log("관리자 확인 DB 오류", e);
            resp.sendError(500);
            return null;
        }
    }

    private static String tab(HttpServletRequest req) {
        String p = req.getPathInfo();
        if (p == null) return null;
        for (String t : TABS) if (p.equals("/" + t)) return t;
        return null;
    }

    private static String csrf(HttpSession s) {
        String t = (String) s.getAttribute("csrf");
        if (t == null) {
            byte[] b = new byte[24];
            RANDOM.nextBytes(b);
            t = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
            s.setAttribute("csrf", t);
        }
        return t;
    }

    private static Long num(String v) {
        if (v == null || !v.strip().matches("\\d{1,9}")) return null;
        return Long.parseLong(v.strip());
    }

    private static String trim(String v) {
        return v == null ? "" : v.strip();
    }
}
