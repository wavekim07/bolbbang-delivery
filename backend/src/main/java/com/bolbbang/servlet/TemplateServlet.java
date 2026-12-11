package com.bolbbang.servlet;

import com.bolbbang.dao.TemplateDao;
import com.bolbbang.util.Json;
import com.bolbbang.util.Msg;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/** GET /api/templates : 발행 첫 화면(S3)의 약속 종류 목록 (F2). 켜진 것만, 순서대로 */
@WebServlet("/api/templates")
public class TemplateServlet extends HttpServlet {
    private final TemplateDao templates = new TemplateDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Json.send(resp, 200, templates.listActive());
        } catch (SQLException e) {
            log("템플릿 조회 실패", e);
            Json.send(resp, 500, Msg.of("잠시 후 다시 시도해 주세요"));
        }
    }
}
