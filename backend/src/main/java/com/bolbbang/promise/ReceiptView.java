package com.bolbbang.promise;

import com.bolbbang.promise.PromiseDao.Promise;
import com.bolbbang.util.Kst;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/** JSP 화면(W1·W2)에 보낼 글자들. 상태 라벨은 날짜로 계산 (저장하지 않음) */
public final class ReceiptView {
    private ReceiptView() {}

    private static final String DAYS = "월화수목금토일";

    public static String date(LocalDate d) {
        if (d == null) return "미정";
        return d.getMonthValue() + "/" + d.getDayOfMonth() + "(" + DAYS.charAt(d.getDayOfWeek().getValue() - 1) + ")";
    }

    /** 반송: 수령 대기인데 반송 기한(발행 + return_days)이 지남 */
    public static boolean returned(Promise p, LocalDateTime now) {
        return "PENDING".equals(p.status()) && !now.isBefore(p.createdAt().plusDays(p.returnDays()));
    }

    /** 삼켜버렸어요: 약속 됐는데 날짜 없이 받은 날부터 gulp_days(기본 30일)가 지남. 지워지지 않음 */
    public static boolean gulped(Promise p, LocalDateTime now) {
        return "ACTIVE".equals(p.status()) && p.dueDate() == null && p.acceptedAt() != null
                && !now.isBefore(p.acceptedAt().plusDays(p.gulpDays()));
    }

    /** 영수증함 묶음: WAITING(대기) / ONGOING(진행 중) / PAST(지난 것) */
    public static String group(Promise p, LocalDateTime now) {
        if ("PENDING".equals(p.status()) && !returned(p, now)) return "WAITING";
        if ("ACTIVE".equals(p.status())) return "ONGOING";
        return "PAST";
    }

    /** 화면 상태: 반송 / 수령 대기 / 예정 / 확인 필요 / 날짜 미정 / 인사로만 ... */
    public static String state(Promise p, LocalDateTime now) {
        if (returned(p, now)) return "반송";
        return switch (p.status()) {
            case "PENDING" -> "수령 대기";
            case "CANCELED" -> "보내기 취소";
            case "GREETING" -> "인사로만";
            case "DECLINED" -> "받지 않음";
            case "DONE" -> "지켰어요";
            case "CLOSED" -> "끝냄";
            case "SETTLED" -> "퉁침";
            case "ACTIVE" -> p.dueDate() == null ? (gulped(p, now) ? "삼켜버렸어요" : "날짜 미정")
                    : (p.dueDate().isBefore(now.toLocalDate()) ? "확인 필요" : "예정");
            default -> p.status();
        };
    }

    /** 도장 가운데 글자 (상태를 한 글자~두 글자로) */
    public static String stampWord(Promise p, LocalDateTime now) {
        if (returned(p, now)) return "반송";
        return switch (p.status()) {
            case "PENDING" -> "접수";
            case "ACTIVE" -> "약속";
            case "GREETING" -> "인사";
            case "DECLINED" -> "사양";
            case "CANCELED" -> "취소";
            case "DONE" -> "지킴";
            case "CLOSED" -> "끝";
            case "SETTLED" -> "퉁";
            default -> "";
        };
    }

    /** 도장 날짜: 받았으면 받은 날, 아니면 보낸 날 */
    public static String stampDate(Promise p) {
        LocalDateTime t = p.acceptedAt() != null ? p.acceptedAt() : p.createdAt();
        return t.format(DateTimeFormatter.ofPattern("yyyy.MM.dd"));
    }

    public static Map<String, Object> of(Promise p) {
        LocalDateTime now = Kst.now();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("no", p.createdAt().format(DateTimeFormatter.ofPattern("yyyy-MMdd")) + "-" + String.format("%04d", p.id() % 10000));
        m.put("issuerName", p.issuerName());
        m.put("receiverName", p.receiverName());
        m.put("give", "GIVE".equals(p.direction()));
        m.put("content", p.content());
        m.put("dueDate", date(p.dueDate()));
        m.put("placeNote", p.placeNote());
        m.put("status", p.status());
        m.put("state", state(p, now));
        m.put("returned", returned(p, now));
        m.put("stampWord", stampWord(p, now));
        m.put("stampDate", stampDate(p));
        m.put("returnUntil", date(p.createdAt().plusDays(p.returnDays()).toLocalDate()));
        return m;
    }
}
