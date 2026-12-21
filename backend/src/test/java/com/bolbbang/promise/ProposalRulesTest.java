package com.bolbbang.promise;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ProposalRulesTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 11);

    @Test
    void 종류() {
        assertNull(ProposalRules.check("DONE", null, null, null, TODAY));
        assertNull(ProposalRules.check("CLOSE", null, null, "미안해 이번엔 못 하겠어", TODAY));
        assertNull(ProposalRules.check("SETTLE", null, null, null, TODAY)); // 퉁치기(12-21 추가): 상대 영수증 조건은 Ledger.settleError
        assertNotNull(ProposalRules.check("WHATEVER", null, null, null, TODAY));
        assertNotNull(ProposalRules.check(null, null, null, null, TODAY));
    }

    @Test
    void 날짜_바꾸기() {
        assertNull(ProposalRules.check("EXTEND", "2026-12-27", LocalDate.of(2026, 12, 20), null, TODAY));
        assertNotNull(ProposalRules.check("EXTEND", "", null, null, TODAY));
        assertNotNull(ProposalRules.check("EXTEND", "2026-12-10", null, null, TODAY));
        assertNotNull(ProposalRules.check("EXTEND", "2026-12-20", LocalDate.of(2026, 12, 20), null, TODAY));
    }

    @Test
    void 한마디는_50자_한_줄() {
        assertNotNull(ProposalRules.check("DONE", null, null, "가".repeat(51), TODAY));
        assertNotNull(ProposalRules.check("DONE", null, null, "줄\n바꿈", TODAY));
    }
}
