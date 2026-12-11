package com.bolbbang.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** 로그인 상태는 서버 세션에 회원 번호·닉네임으로 보관 */
public final class Auth {
    private Auth() {}

    public static final String MEMBER_ID = "memberId";
    public static final String NICKNAME = "nickname";

    /** 로그인한 회원 번호, 로그인 안 했으면 null */
    public static Long memberId(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (Long) s.getAttribute(MEMBER_ID);
    }

    /** 로그인 처리. 세션 번호를 새로 바꿔서 로그인 전 번호를 훔쳐 쓰는 공격(세션 고정)을 막음 */
    public static void login(HttpServletRequest req, long memberId, String nickname) {
        HttpSession s = req.getSession(false);
        if (s != null) req.changeSessionId();
        s = req.getSession(true);
        s.setAttribute(MEMBER_ID, memberId);
        s.setAttribute(NICKNAME, nickname);
    }

    public static void logout(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s != null) s.invalidate();
    }
}
