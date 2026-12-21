package com.bolbbang.promise;

import java.time.LocalDate;

/** 제안(F10) 입력 규칙. 틀리면 화면 문장, 맞으면 null */
public final class ProposalRules {
    private ProposalRules() {}

    public static String check(String type, String newDueRaw, LocalDate currentDue, String memo, LocalDate today) {
        if (!"DONE".equals(type) && !"EXTEND".equals(type) && !"CLOSE".equals(type) && !"SETTLE".equals(type)) return "제안 종류가 맞지 않아요";
        if ("EXTEND".equals(type)) {
            if (newDueRaw == null || newDueRaw.isEmpty()) return "바꿀 날짜를 골라 주세요";
            String err = PromiseRules.checkDueDate(newDueRaw, today);
            if (err != null) return err;
            if (LocalDate.parse(newDueRaw).equals(currentDue)) return "지금 날짜와 같아요";
        }
        if (memo != null && !memo.isEmpty()) {
            if (memo.codePointCount(0, memo.length()) > 50) return "한마디는 50자까지예요";
            if (memo.chars().anyMatch(Character::isISOControl)) return "한마디는 한 줄로 적어 주세요";
        }
        return null;
    }
}
