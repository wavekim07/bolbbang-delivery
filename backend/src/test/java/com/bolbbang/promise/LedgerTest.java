package com.bolbbang.promise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.bolbbang.promise.PromiseDao.Promise;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LedgerTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 21, 20, 0);
    private static final long ME = 1;

    /** issuer 보낸 사람, receiverId(null=비회원), 이름, 방향, 상태, 받은 날(며칠 전) */
    private static Promise p(long id, long issuer, Long receiverId, String recvName, String dir, String status, int daysAgo, String kind) {
        LocalDateTime t = NOW.minusDays(daysAgo);
        return new Promise(id, "c" + id, issuer, issuer == ME ? "나" : "민수", receiverId, recvName, dir, null, kind,
                "약속" + id, null, null, status, 30, 7, t, "PENDING".equals(status) ? null : t, false);
    }

    @Test
    void 잔고는_진행중만_상대별로_쏠것_받을것() {
        List<Map<String, Object>> rows = Ledger.balance(List.of(
                p(1, ME, 2L, "민수", "GIVE", "ACTIVE", 1, "MEAL"),      // 내가 민수에게 쏨
                p(2, 2, ME, "나", "GIVE", "ACTIVE", 2, "MEAL"),         // 민수가 나에게 쏨 → 받을 것
                p(3, ME, 2L, "민수", "TAKE", "ACTIVE", 40, "DRINK"),    // 내가 받을게 → 받을 것, 삼켜짐
                p(4, ME, null, "지은", "GIVE", "ACTIVE", 1, "MEAL"),     // 비회원 지은
                p(5, ME, 2L, "민수", "GIVE", "DONE", 1, "MEAL"),         // 끝난 건 안 셈
                p(6, ME, null, "민수", "GIVE", "ACTIVE", 1, "MEAL")),    // 이름만 같은 비회원 민수는 다른 사람
                ME, NOW);
        assertEquals(3, rows.size());
        Map<String, Object> minsu = rows.get(0);
        assertEquals("m2", minsu.get("key"));
        assertEquals(1, minsu.get("give"));
        assertEquals(2, minsu.get("take"));
        assertEquals(1, minsu.get("gulped"));
        assertEquals("n지은", rows.get(1).get("key"));
        assertEquals("n민수", rows.get(2).get("key"));
    }

    @Test
    void 리캡은_기간안_발행만_세고_월별은_올해전체() {
        List<Promise> mine = List.of(
                p(1, ME, 2L, "민수", "GIVE", "DONE", 3, "MEAL"),
                p(2, 2, ME, "나", "GIVE", "ACTIVE", 40, "DRINK"),      // 11월, 삼켜짐(40일)
                p(3, ME, 2L, "민수", "GIVE", "GREETING", 5, "MEAL"),
                p(4, ME, 2L, "민수", "GIVE", "CANCELED", 1, "MEAL"),   // 취소는 안 셈
                p(5, ME, null, "지은", "GIVE", "ACTIVE", 1, "MEAL"));
        Map<String, Object> month = Ledger.recap(mine, ME, "month", Set.of(1L), NOW);
        assertEquals(3, month.get("sent"));
        assertEquals(0, month.get("got"));
        assertEquals(1, month.get("kept"));
        assertEquals(1, month.get("greeting"));
        assertEquals(1, month.get("spit"));
        assertEquals("MEAL", month.get("topKind"));
        assertNull(month.get("longest"));                          // 삼켜진 건 11월에 생김

        Map<String, Object> year = Ledger.recap(mine, ME, "year", Set.of(), NOW);
        assertEquals(1, year.get("got"));
        assertEquals("민수", year.get("topPerson"));
        @SuppressWarnings("unchecked")
        Map<String, Object> longest = (Map<String, Object>) year.get("longest");
        assertEquals(40L, longest.get("days"));
        @SuppressWarnings("unchecked")
        List<Integer> months = (List<Integer>) year.get("months");
        assertEquals(1, months.get(10));
        assertEquals(3, months.get(11));
    }

    @Test
    void 퉁치기는_같은_회원과_반대방향_진행중_두개만() {
        Promise give = p(1, ME, 2L, "민수", "GIVE", "ACTIVE", 1, "MEAL");     // 내가 민수에게 쏨
        Promise take = p(2, 2, ME, "나", "GIVE", "ACTIVE", 1, "DRINK");       // 민수가 나에게 쏨
        assertNull(Ledger.settleError(give, take, ME));
        assertEquals("내가 쏘는 약속 하나와 받는 약속 하나를 골라 주세요",
                Ledger.settleError(give, p(3, ME, 2L, "민수", "GIVE", "ACTIVE", 1, "MEAL"), ME));
        assertEquals("같은 사람과의 약속끼리만 퉁칠 수 있어요",
                Ledger.settleError(give, p(4, 3, ME, "나", "GIVE", "ACTIVE", 1, "MEAL"), ME));
        assertEquals("진행 중인 약속끼리만 퉁칠 수 있어요",
                Ledger.settleError(give, p(5, 2, ME, "나", "GIVE", "DONE", 1, "MEAL"), ME));
        assertEquals("퉁치기는 둘 다 가입한 사이에서만 할 수 있어요",
                Ledger.settleError(p(6, ME, null, "지은", "GIVE", "ACTIVE", 1, "MEAL"), p(7, ME, null, "지은", "TAKE", "ACTIVE", 1, "MEAL"), ME));
        assertEquals("퉁칠 영수증 두 개를 골라 주세요",
                Ledger.settleError(give, p(8, 2, 3L, "남", "GIVE", "ACTIVE", 1, "MEAL"), ME)); // 내 영수증 아님
        assertEquals("퉁칠 영수증 두 개를 골라 주세요", Ledger.settleError(give, give, ME));
    }
}
