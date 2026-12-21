package com.bolbbang.servlet;

import com.bolbbang.auth.Auth;
import com.bolbbang.promise.Ledger;
import com.bolbbang.promise.PromiseDao;
import com.bolbbang.util.Json;
import com.bolbbang.util.Kst;
import com.bolbbang.util.Msg;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Set;

/**
 * GET /api/balance               잔고(F13): 진행 중 약속을 상대별로 (쏠 것·받을 것·삼켜진 것)
 * GET /api/records?range=month|year|all   Recap(F14): 나만 보는 약속 기록
 * 둘 다 로그인한 본인 것만. 영수증함과 같은 목록(내가 조용히 닫은 것·관리자가 숨긴 것 제외)으로 계산.
 */
@WebServlet(urlPatterns = {"/api/balance", "/api/records"})
public class LedgerServlet extends HttpServlet {
    private final PromiseDao promises = new PromiseDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Long me = Auth.memberId(req);
        if (me == null) {
            Json.send(resp, 401, Msg.of("로그인이 필요해요"));
            return;
        }
        try {
            if ("/api/balance".equals(req.getServletPath())) {
                Json.send(resp, 200, Ledger.balance(promises.listMine(me), me, Kst.now(), promises.busyIds(me)));
                return;
            }
            String range = req.getParameter("range") == null ? "year" : req.getParameter("range");
            if (!Set.of("month", "year", "all").contains(range)) {
                Json.send(resp, 400, Msg.of("기간은 month, year, all 중 하나예요"));
                return;
            }
            Json.send(resp, 200, Ledger.recap(promises.listMine(me), me, range, promises.spitIds(me), Kst.now()));
        } catch (SQLException e) {
            log("잔고·기록 DB 오류", e);
            Json.send(resp, 500, Msg.of("잠시 후 다시 시도해 주세요"));
        }
    }
}
