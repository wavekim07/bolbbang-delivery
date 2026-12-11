package com.bolbbang.promise;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bolbbang.promise.PromiseDao.Promise;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class InboxTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 11, 20, 0);

    private static Promise p(long id, String status, LocalDate due, LocalDateTime created, LocalDateTime accepted) {
        return new Promise(id, "c" + id, 1, "파도김", 2L, "민수", "GIVE", null, null, "약속" + id, due, null,
                status, 30, 7, created, accepted, false);
    }

    @Test
    void 상태는_날짜로_계산() {
        LocalDateTime d = NOW.minusDays(1);
        assertEquals("예정", ReceiptView.state(p(1, "ACTIVE", NOW.toLocalDate(), d, d), NOW)); // 오늘은 아직 예정
        assertEquals("확인 필요", ReceiptView.state(p(2, "ACTIVE", NOW.toLocalDate().minusDays(1), d, d), NOW));
        assertEquals("날짜 미정", ReceiptView.state(p(3, "ACTIVE", null, NOW.minusDays(29), NOW.minusDays(29)), NOW));
        assertEquals("삼켜버렸어요", ReceiptView.state(p(4, "ACTIVE", null, NOW.minusDays(30), NOW.minusDays(30)), NOW));
        assertEquals("수령 대기", ReceiptView.state(p(5, "PENDING", null, NOW.minusDays(6), null), NOW));
        assertEquals("반송", ReceiptView.state(p(6, "PENDING", null, NOW.minusDays(7), null), NOW));
    }

    @Test
    void 정렬은_확인필요_날짜가까운순_최근발행순() {
        LocalDateTime d = NOW.minusDays(3);
        List<Inbox.Item> items = Inbox.build(List.of(
                p(1, "ACTIVE", null, NOW.minusDays(2), NOW.minusDays(2)),           // 날짜 미정, 최근
                p(2, "ACTIVE", null, NOW.minusDays(5), NOW.minusDays(5)),           // 날짜 미정, 예전
                p(3, "ACTIVE", NOW.toLocalDate().plusDays(9), d, d),                 // 예정 9일 뒤
                p(4, "ACTIVE", NOW.toLocalDate().minusDays(1), d, d),                // 확인 필요
                p(5, "ACTIVE", NOW.toLocalDate().plusDays(2), d, d)), NOW);          // 예정 2일 뒤
        assertEquals(List.of(4L, 5L, 3L, 1L, 2L), items.stream().map(i -> i.p().id()).toList());
    }

    @Test
    void 묶음() {
        assertEquals("WAITING", ReceiptView.group(p(1, "PENDING", null, NOW, null), NOW));
        assertEquals("PAST", ReceiptView.group(p(2, "PENDING", null, NOW.minusDays(8), null), NOW));
        assertEquals("ONGOING", ReceiptView.group(p(3, "ACTIVE", null, NOW, NOW), NOW));
        assertEquals("PAST", ReceiptView.group(p(4, "GREETING", null, NOW, NOW), NOW));
    }
}
