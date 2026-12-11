package com.bolbbang.promise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PromiseRulesTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 11);

    @Test
    void 날짜는_선택이고_오늘부터_1년_안() {
        assertNull(PromiseRules.checkDueDate(null, TODAY));
        assertNull(PromiseRules.checkDueDate("", TODAY));
        assertNull(PromiseRules.checkDueDate("2026-12-11", TODAY));
        assertNull(PromiseRules.checkDueDate("2027-12-11", TODAY));
        assertNotNull(PromiseRules.checkDueDate("2026-12-10", TODAY));
        assertNotNull(PromiseRules.checkDueDate("2027-12-12", TODAY));
        assertNotNull(PromiseRules.checkDueDate("2026-02-30", TODAY));
        assertNotNull(PromiseRules.checkDueDate("12/20", TODAY));
    }

    @Test
    void 내용은_1에서_100자_한_줄() {
        assertNull(PromiseRules.checkContent("삼겹살 1회 쏜다"));
        assertNotNull(PromiseRules.checkContent(""));
        assertNull(PromiseRules.checkContent("가".repeat(100)));
        assertNotNull(PromiseRules.checkContent("가".repeat(101)));
        assertNotNull(PromiseRules.checkContent("첫 줄\n둘째 줄"));
    }

    @Test
    void 방향과_이름() {
        assertNull(PromiseRules.checkDirection("GIVE"));
        assertNotNull(PromiseRules.checkDirection("give"));
        assertNull(PromiseRules.checkReceiverName("민수"));
        assertNotNull(PromiseRules.checkReceiverName(""));
        assertNotNull(PromiseRules.checkReceiverName("열한글자짜리이름입니다"));
        assertNull(PromiseRules.checkPlaceNote(null));
    }

    @Test
    void 코드는_22자_영숫자이고_겹치지_않음() {
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 10_000; i++) {
            String c = Codes.next();
            assertEquals(22, c.length());
            assertEquals(true, c.matches("[A-Za-z0-9]{22}"));
            seen.add(c);
        }
        assertEquals(10_000, seen.size());
    }
}
