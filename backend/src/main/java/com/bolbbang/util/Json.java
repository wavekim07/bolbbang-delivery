package com.bolbbang.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** REST 응답을 JSON으로 보내는 도우미 */
public final class Json {
    private Json() {}

    public static final Gson GSON = new GsonBuilder().serializeNulls().create();

    public static void send(HttpServletResponse resp, int status, Object body) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json; charset=UTF-8");
        resp.getWriter().write(GSON.toJson(body));
    }
}
