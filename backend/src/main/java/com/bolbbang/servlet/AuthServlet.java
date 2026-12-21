package com.bolbbang.servlet;

import com.bolbbang.auth.Auth;
import com.bolbbang.auth.MemberRules;
import com.bolbbang.dao.MemberDao;
import com.bolbbang.dao.MemberDao.Member;
import com.bolbbang.util.Body;
import com.bolbbang.util.Json;
import com.bolbbang.util.Msg;
import com.google.gson.JsonObject;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 회원 REST API (F1)
 *  POST /api/auth/signup  {loginId, password, nickname} → 201 + 내 정보 (가입하면 바로 로그인)
 *  POST /api/auth/login   {loginId, password}           → 200 + 내 정보
 *  POST /api/auth/logout                                → 204
 *  GET  /api/auth/me                                    → 200 + 내 정보 / 401
 */
@WebServlet("/api/auth/*")
public class AuthServlet extends HttpServlet {
    private static final com.bolbbang.auth.LoginLimiter LIMITER = new com.bolbbang.auth.LoginLimiter();

    private final MemberDao members = new MemberDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (!"/me".equals(req.getPathInfo())) {
            Json.send(resp, 404, Msg.of("없는 주소예요"));
            return;
        }
        Long id = Auth.memberId(req);
        if (id == null) {
            Json.send(resp, 401, Msg.of("로그인이 필요해요"));
            return;
        }
        try {
            Member m = members.find(id);
            if (m == null) { // 세션은 남았는데 회원이 없는 경우
                Auth.logout(req, resp);
                Json.send(resp, 401, Msg.of("로그인이 필요해요"));
                return;
            }
            Json.send(resp, 200, view(m));
        } catch (SQLException e) {
            fail(resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo() == null ? "" : req.getPathInfo();
        if ("/logout".equals(path)) {
            Auth.logout(req, resp);
            resp.setStatus(204);
            return;
        }
        JsonObject body = Body.read(req);
        if (body == null) {
            Json.send(resp, 400, Msg.of("요청 형식이 맞지 않아요"));
            return;
        }
        try {
            switch (path) {
                case "/signup" -> signup(req, resp, body);
                case "/login" -> login(req, resp, body);
                default -> Json.send(resp, 404, Msg.of("없는 주소예요"));
            }
        } catch (SQLException e) {
            fail(resp, e);
        }
    }

    private void signup(HttpServletRequest req, HttpServletResponse resp, JsonObject body)
            throws IOException, SQLException {
        String loginId = Body.str(body, "loginId");
        String nickname = Body.str(body, "nickname");
        String password = body.has("password") && body.get("password").isJsonPrimitive()
                ? body.get("password").getAsString() : null; // 비밀번호는 공백도 그대로 씀
        String err = firstError(MemberRules.checkLoginId(loginId),
                MemberRules.checkPassword(password), MemberRules.checkNickname(nickname));
        if (err != null) {
            Json.send(resp, 400, Msg.of(err));
            return;
        }
        if (members.exists(loginId)) {
            Json.send(resp, 409, Msg.of("이미 쓰고 있는 아이디예요"));
            return;
        }
        Member m = members.create(loginId, password, nickname);
        if (m == null) {
            Json.send(resp, 409, Msg.of("이미 쓰고 있는 아이디예요"));
            return;
        }
        Auth.login(req, resp, m.id(), m.nickname());
        Json.send(resp, 201, view(m));
    }

    private void login(HttpServletRequest req, HttpServletResponse resp, JsonObject body)
            throws IOException, SQLException {
        String loginId = Body.str(body, "loginId");
        String password = body.has("password") && body.get("password").isJsonPrimitive()
                ? body.get("password").getAsString() : null;
        if (loginId == null || loginId.isEmpty() || password == null || password.isEmpty()) {
            Json.send(resp, 400, Msg.of("아이디와 비밀번호를 적어 주세요"));
            return;
        }
        long now = System.currentTimeMillis();
        if (LIMITER.blocked(loginId, now)) {
            Json.send(resp, 429, Msg.of("여러 번 틀려서 잠시 막혔어요. 10분 뒤에 다시 해 주세요"));
            return;
        }
        Member m = members.login(loginId, password);
        if (m == null) {
            LIMITER.fail(loginId, now);
            // 아이디가 틀렸는지 비밀번호가 틀렸는지 알려 주지 않음 (아이디 존재 여부 숨김)
            Json.send(resp, 401, Msg.of("아이디 또는 비밀번호가 맞지 않아요"));
            return;
        }
        LIMITER.success(loginId);
        Auth.login(req, resp, m.id(), m.nickname());
        Json.send(resp, 200, view(m));
    }

    private static Map<String, Object> view(Member m) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", m.id());
        out.put("loginId", m.loginId());
        out.put("nickname", m.nickname());
        out.put("admin", "ADMIN".equals(m.role()));
        return out;
    }

    private static String firstError(String... errs) {
        for (String e : errs) if (e != null) return e;
        return null;
    }

    private void fail(HttpServletResponse resp, SQLException e) throws IOException {
        log("회원 처리 중 DB 오류", e);
        Json.send(resp, 500, Msg.of("잠시 후 다시 시도해 주세요"));
    }
}
