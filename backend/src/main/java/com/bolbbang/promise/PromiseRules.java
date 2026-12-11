package com.bolbbang.promise;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** 발행(F3) 입력 규칙. 틀리면 화면에 보일 문장, 맞으면 null */
public final class PromiseRules {
    private PromiseRules() {}

    public static String checkDirection(String d) {
        return "GIVE".equals(d) || "TAKE".equals(d) ? null : "쏠게/받을게 중 하나를 골라 주세요";
    }

    public static String checkReceiverName(String name) {
        if (name == null || name.isEmpty()) return "누구와의 약속인지 적어 주세요";
        if (name.codePointCount(0, name.length()) > 10) return "상대 이름은 10자까지예요";
        if (name.chars().anyMatch(Character::isISOControl)) return "상대 이름에 쓸 수 없는 글자가 있어요";
        return null;
    }

    public static String checkContent(String content) {
        if (content == null || content.isEmpty()) return "한 줄 내용을 적어 주세요";
        if (content.codePointCount(0, content.length()) > 100) return "내용은 100자까지예요";
        if (content.chars().anyMatch(Character::isISOControl)) return "내용은 한 줄로 적어 주세요";
        return null;
    }

    public static String checkPlaceNote(String note) {
        if (note == null || note.isEmpty()) return null;
        if (note.codePointCount(0, note.length()) > 100) return "장소 메모는 100자까지예요";
        if (note.chars().anyMatch(Character::isISOControl)) return "장소 메모는 한 줄로 적어 주세요";
        return null;
    }

    /** 날짜는 선택. 있으면 yyyy-MM-dd 이고 오늘(한국 시간) 이후, 1년 안 */
    public static String checkDueDate(String raw, LocalDate today) {
        if (raw == null || raw.isEmpty()) return null;
        LocalDate d;
        try {
            d = LocalDate.parse(raw);
        } catch (DateTimeParseException e) {
            return "날짜 형식이 맞지 않아요";
        }
        if (d.isBefore(today)) return "지난 날짜는 고를 수 없어요";
        if (d.isAfter(today.plusYears(1))) return "날짜는 1년 안으로 골라 주세요";
        return null;
    }
}
