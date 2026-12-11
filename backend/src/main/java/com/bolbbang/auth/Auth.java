package com.bolbbang.auth;

import com.bolbbang.dao.LoginTokenDao;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 로그인 상태: 평소에는 서버 세션(회원 번호·닉네임)을 쓰고,
 * 서버가 재배포·재시작돼 세션이 사라지면 로그인 유지 쿠키(bb_login)로 DB에서 찾아 세션을 다시 만든다. (12-11)
 */
public final class Auth {
    private Auth() {}

    public static final String MEMBER_ID = "memberId";
    public static final String NICKNAME = "nickname";
    static final String COOKIE = "bb_login";
    private static final LoginTokenDao TOKENS = new LoginTokenDao();
    private static final Logger LOG = Logger.getLogger(Auth.class.getName());

    /** 로그인한 회원 번호, 로그인 안 했으면 null */
    public static Long memberId(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        Long id = s == null ? null : (Long) s.getAttribute(MEMBER_ID);
        if (id != null) return id;
        String token = cookie(req);
        if (token == null) return null;
        try {
            LoginTokenDao.Who who = TOKENS.find(token);
            if (who == null) return null;
            // 세션이 날아간 경우: 쿠키로 확인한 회원으로 세션을 다시 만듦
            HttpSession fresh = req.getSession(true);
            fresh.setAttribute(MEMBER_ID, who.memberId());
            fresh.setAttribute(NICKNAME, who.nickname());
            return who.memberId();
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "로그인 유지 토큰 확인 실패", e);
            return null;
        }
    }

    /** 로그인 처리. 세션 번호를 새로 바꿔서 세션 고정 공격을 막고, 로그인 유지 쿠키를 줌 */
    public static void login(HttpServletRequest req, HttpServletResponse resp, long memberId, String nickname) throws SQLException {
        HttpSession s = req.getSession(false);
        if (s != null) req.changeSessionId();
        s = req.getSession(true);
        s.setAttribute(MEMBER_ID, memberId);
        s.setAttribute(NICKNAME, nickname);
        String old = cookie(req);
        if (old != null) TOKENS.delete(old);
        resp.addCookie(make(req, TOKENS.create(memberId), LoginTokenDao.DAYS * 24 * 60 * 60));
    }

    /** 로그아웃: 세션과 DB 토큰을 지우고 쿠키도 없앰 */
    public static void logout(HttpServletRequest req, HttpServletResponse resp) {
        HttpSession s = req.getSession(false);
        if (s != null) s.invalidate();
        String token = cookie(req);
        if (token != null) {
            try {
                TOKENS.delete(token);
            } catch (SQLException e) {
                LOG.log(Level.WARNING, "로그인 유지 토큰 삭제 실패", e);
            }
            resp.addCookie(make(req, "", 0));
        }
    }

    private static String cookie(HttpServletRequest req) {
        if (req.getCookies() == null) return null;
        for (Cookie c : req.getCookies()) {
            if (COOKIE.equals(c.getName()) && !c.getValue().isEmpty()) return c.getValue();
        }
        return null;
    }

    private static Cookie make(HttpServletRequest req, String value, int maxAge) {
        Cookie c = new Cookie(COOKIE, value);
        c.setPath("/");
        c.setMaxAge(maxAge);
        c.setHttpOnly(true);
        // Vercel(https) → Railway 로 넘어온 요청은 X-Forwarded-Proto 로 https 여부를 앎
        c.setSecure(req.isSecure() || "https".equalsIgnoreCase(req.getHeader("X-Forwarded-Proto")));
        c.setAttribute("SameSite", "Lax");
        return c;
    }
}
