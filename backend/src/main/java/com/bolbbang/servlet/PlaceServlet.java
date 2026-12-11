package com.bolbbang.servlet;

import com.bolbbang.auth.Auth;
import com.bolbbang.place.NaverLocal;
import com.bolbbang.util.Json;
import com.bolbbang.util.Msg;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;

/**
 * GET /api/places?q=검색어 : 장소 검색 (F4, 로그인 필요)
 * 서버가 네이버 지역 검색을 대신 호출해서 최대 5개를 돌려줌. 키는 브라우저로 나가지 않음.
 * 한 사람이 1분에 10번까지만 (네이버 한도 일 500회 보호).
 */
@WebServlet("/api/places")
public class PlaceServlet extends HttpServlet {
    private static final int PER_MINUTE = 10;
    private final NaverLocal naver = new NaverLocal();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (Auth.memberId(req) == null) {
            Json.send(resp, 401, Msg.of("로그인이 필요해요"));
            return;
        }
        String q = req.getParameter("q") == null ? "" : req.getParameter("q").strip();
        if (q.isEmpty() || q.codePointCount(0, q.length()) > 50) {
            Json.send(resp, 400, Msg.of("검색어는 1~50자로 적어 주세요"));
            return;
        }
        if (!allow(req.getSession(false))) {
            Json.send(resp, 429, Msg.of("검색을 너무 자주 했어요. 1분 뒤에 다시 해 주세요"));
            return;
        }
        try {
            Json.send(resp, 200, Map.of("source", "네이버 검색", "places", naver.search(q)));
        } catch (NaverLocal.NotConfigured e) {
            Json.send(resp, 503, Msg.of("장소 검색이 아직 준비 중이에요. 장소는 메모로 적어 주세요"));
        } catch (NaverLocal.Upstream e) {
            log("네이버 지역 검색 실패: " + e.getMessage());
            Json.send(resp, 502, Msg.of("지금은 장소 검색이 안 돼요. 장소는 메모로 적어 주세요"));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            Json.send(resp, 502, Msg.of("지금은 장소 검색이 안 돼요"));
        }
    }

    /** 세션별 최근 1분 호출 시각을 기억해 10번 넘으면 막음 */
    @SuppressWarnings("unchecked")
    private static boolean allow(HttpSession s) {
        if (s == null) return false;
        synchronized (s) {
            Deque<Long> times = (Deque<Long>) s.getAttribute("placeSearchTimes");
            if (times == null) {
                times = new ArrayDeque<>();
                s.setAttribute("placeSearchTimes", times);
            }
            long now = System.currentTimeMillis();
            while (!times.isEmpty() && now - times.peekFirst() > 60_000) times.pollFirst();
            if (times.size() >= PER_MINUTE) return false;
            times.addLast(now);
            return true;
        }
    }
}
