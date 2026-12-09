package com.bolbbang.servlet;

import com.bolbbang.util.Db;
import com.bolbbang.util.Json;
import com.bolbbang.util.Kst;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/** GET /api/health : 서버가 살아 있는지, DB에 붙는지 확인 (배포 확인용) */
@WebServlet("/api/health")
public class HealthServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ok", true);
        body.put("now", Kst.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        boolean db;
        try (Connection c = Db.get()) {
            db = c.isValid(2);
        } catch (Exception e) {
            db = false;
            log("DB 연결 실패: " + e.getMessage());
        }
        body.put("db", db);
        Json.send(resp, 200, body);
    }
}
