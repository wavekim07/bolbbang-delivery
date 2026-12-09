package com.bolbbang.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** GET /r/{code} : 받는 사람이 앱 없이 여는 수령 페이지 (W1). 지금은 화면 틀만 */
@WebServlet("/r/*")
public class ReceiveServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo();
        String code = (path == null) ? "" : path.substring(1);
        // 코드는 영문·숫자만 받음 (화면에 그대로 내보내지 않도록 먼저 거름)
        if (!code.matches("[A-Za-z0-9]{1,22}")) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        req.setAttribute("code", code);
        req.getRequestDispatcher("/WEB-INF/views/receive.jsp").forward(req, resp);
    }
}
