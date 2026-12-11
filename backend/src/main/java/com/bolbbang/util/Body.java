package com.bolbbang.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;

/** 요청 본문(JSON)을 읽는 도우미. JSON이 아니면 null (폼으로 몰래 보내는 요청을 막는 효과도 있음) */
public final class Body {
    private Body() {}

    private static final int MAX_CHARS = 10_000;

    public static JsonObject read(HttpServletRequest req) throws IOException {
        String type = req.getContentType();
        if (type == null || !type.toLowerCase().startsWith("application/json")) return null;
        req.setCharacterEncoding("UTF-8");
        StringBuilder sb = new StringBuilder();
        try (BufferedReader r = req.getReader()) {
            char[] buf = new char[1024];
            int n;
            while ((n = r.read(buf)) != -1) {
                sb.append(buf, 0, n);
                if (sb.length() > MAX_CHARS) return null;
            }
        }
        try {
            JsonElement el = JsonParser.parseString(sb.toString());
            return el.isJsonObject() ? el.getAsJsonObject() : null;
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** 문자열 칸 꺼내기. 없거나 문자열이 아니면 null, 앞뒤 공백은 뗌 */
    public static String str(JsonObject o, String key) {
        if (o == null || !o.has(key) || !o.get(key).isJsonPrimitive()) return null;
        return o.get(key).getAsString().strip();
    }
}
