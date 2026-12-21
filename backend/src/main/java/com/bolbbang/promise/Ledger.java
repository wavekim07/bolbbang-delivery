package com.bolbbang.promise;

import com.bolbbang.promise.PromiseDao.Promise;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 잔고(F13, S8)와 Recap(F14, S9) 계산. DB를 읽지 않는 순수 계산이라 테스트로 확인함.
 * 점수·순위는 만들지 않음(PRD "하지 않는 것": 신용 점수 표현). 개수와 기억만 보여 줌.
 */
public final class Ledger {
    private Ledger() {}

    /** 상대 구분: 회원이면 회원 번호, 비회원이면 보낸 사람이 적은 이름 (같은 이름 회원·비회원은 다른 사람으로 봄) */
    static String key(Promise p, long me) {
        boolean iIssued = p.issuerId() == me;
        if (!iIssued) return "m" + p.issuerId();
        return p.receiverId() != null ? "m" + p.receiverId() : "n" + p.receiverName();
    }

    static String otherName(Promise p, long me) {
        return p.issuerId() == me ? p.receiverName() : p.issuerName();
    }

    /** 내가 쏘는 쪽인지: GIVE면 보낸 사람, TAKE면 받은 사람이 쏨 */
    static boolean iGive(Promise p, long me) {
        return "GIVE".equals(p.direction()) == (p.issuerId() == me);
    }

    // ───── 잔고 ─────

    /** 진행 중(ACTIVE) 약속을 상대별로 묶음. 정렬은 화면에서(이름순·많은 순) */
    public static List<Map<String, Object>> balance(List<Promise> mine, long me, LocalDateTime now) {
        return balance(mine, me, now, Set.of());
    }

    /** busy = 기다리는 제안이 걸린 약속 번호 (화면에서 "제안 대기 중" 표시, 퉁치기 후보에서 뺌) */
    public static List<Map<String, Object>> balance(List<Promise> mine, long me, LocalDateTime now, Set<Long> busy) {
        Map<String, Map<String, Object>> byKey = new LinkedHashMap<>();
        for (Promise p : mine) {
            if (!"ACTIVE".equals(p.status())) continue;
            Map<String, Object> row = byKey.computeIfAbsent(key(p, me), k -> {
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("key", k);
                r.put("name", otherName(p, me));
                r.put("member", k.startsWith("m"));
                r.put("give", 0);
                r.put("take", 0);
                r.put("gulped", 0);
                r.put("items", new ArrayList<Map<String, Object>>());
                return r;
            });
            boolean give = iGive(p, me);
            boolean gulped = ReceiptView.gulped(p, now);
            row.merge(give ? "give" : "take", 1, (a, b) -> (Integer) a + (Integer) b);
            if (gulped) row.merge("gulped", 1, (a, b) -> (Integer) a + (Integer) b);
            Map<String, Object> it = new LinkedHashMap<>();
            it.put("id", p.id());
            it.put("content", p.content());
            it.put("templateKind", p.templateKind());
            it.put("iGive", give);
            it.put("state", ReceiptView.state(p, now));
            it.put("dueLabel", ReceiptView.date(p.dueDate()));
            it.put("busy", busy.contains(p.id()));
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> items = (List<Map<String, Object>>) row.get("items");
            items.add(it);
        }
        return new ArrayList<>(byKey.values());
    }

    // ───── Recap ─────

    /** 기간 시작일: month=이번 달 1일, year=올해 1월 1일, all=null(전체) */
    public static LocalDate since(String range, LocalDate today) {
        return switch (range) {
            case "month" -> today.withDayOfMonth(1);
            case "year" -> today.withDayOfYear(1);
            default -> null;
        };
    }

    /**
     * 기간 안에 생긴(발행된) 약속으로 회고를 만듦.
     * spitIds = 삼켜진 뒤 날짜를 잡은(퉤! 꺼낸) 약속 번호 (DB에서 제안 기록으로 구함)
     */
    public static Map<String, Object> recap(List<Promise> mine, long me, String range, Set<Long> spitIds, LocalDateTime now) {
        LocalDate from = since(range, now.toLocalDate());
        int sent = 0, got = 0, kept = 0, greeting = 0, spit = 0, ongoing = 0, gulpedNow = 0, give = 0, take = 0;
        Map<String, Integer> kinds = new LinkedHashMap<>();
        Map<String, Integer> people = new LinkedHashMap<>();
        Map<String, String> peopleName = new LinkedHashMap<>();
        Promise longest = null;
        long longestDays = -1;
        int[] months = new int[12];
        int year = now.getYear();
        for (Promise p : mine) {
            if ("CANCELED".equals(p.status())) continue;
            if (p.createdAt().getYear() == year) months[p.createdAt().getMonthValue() - 1]++;
            if (from != null && p.createdAt().toLocalDate().isBefore(from)) continue;
            if (p.issuerId() == me) sent++; else got++;
            switch (p.status()) {
                case "DONE" -> kept++;
                case "GREETING" -> greeting++;
                case "ACTIVE" -> ongoing++;
                default -> { }
            }
            if (spitIds.contains(p.id())) spit++;
            if (isPromise(p)) {
                if (iGive(p, me)) give++; else take++;
                kinds.merge(p.templateKind() == null ? "ETC" : p.templateKind(), 1, Integer::sum);
                String k = key(p, me);
                people.merge(k, 1, Integer::sum);
                peopleName.putIfAbsent(k, otherName(p, me));
            }
            if (ReceiptView.gulped(p, now)) {
                gulpedNow++;
                long d = ChronoUnit.DAYS.between(p.acceptedAt().toLocalDate(), now.toLocalDate());
                if (d > longestDays) { longestDays = d; longest = p; }
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("range", range);
        out.put("from", from == null ? null : from.toString());
        out.put("sent", sent);
        out.put("got", got);
        out.put("kept", kept);
        out.put("greeting", greeting);
        out.put("spit", spit);
        out.put("ongoing", ongoing);
        out.put("gulpedNow", gulpedNow);
        out.put("give", give);
        out.put("take", take);
        out.put("topKind", top(kinds));
        out.put("topKindCount", kinds.getOrDefault(top(kinds), 0));
        String topPerson = top(people);
        out.put("topPerson", topPerson == null ? null : peopleName.get(topPerson));
        out.put("topPersonCount", topPerson == null ? 0 : people.get(topPerson));
        if (longest != null) {
            Map<String, Object> l = new LinkedHashMap<>();
            l.put("id", longest.id());
            l.put("content", longest.content());
            l.put("other", otherName(longest, me));
            l.put("days", longestDays);
            out.put("longest", l);
        } else {
            out.put("longest", null);
        }
        List<Integer> m = new ArrayList<>();
        for (int v : months) m.add(v);
        out.put("year", year);
        out.put("thisMonth", now.getMonthValue());
        out.put("months", m);
        return out;
    }

    /** 실제로 약속이 된 것(받은 사람이 "약속으로 받기"를 한 것): 진행 중·지킴·끝냄·퉁침 */
    static boolean isPromise(Promise p) {
        return Set.of("ACTIVE", "DONE", "CLOSED", "SETTLED").contains(p.status());
    }

    /** 가장 많은 것. 같으면 먼저 나온 것(최근 약속부터 들어오므로 최근 쪽) */
    static String top(Map<String, Integer> counts) {
        return counts.entrySet().stream().max(Comparator.comparingInt(Map.Entry::getValue)).map(Map.Entry::getKey).orElse(null);
    }

    // ───── 퉁치기 (F18) ─────

    /**
     * 퉁치기 할 수 있는 두 영수증인지. 맞으면 null, 아니면 화면 문장.
     * 조건: 둘 다 내 영수증, 둘 다 진행 중, 같은 상대(둘 다 가입한 회원 사이), 한쪽은 내가 쏘고 한쪽은 받음.
     * 비회원은 이름만으로는 같은 사람인지 확실히 알 수 없어서 제외함.
     */
    public static String settleError(Promise a, Promise b, long me) {
        if (a == null || b == null || a.id() == b.id()) return "퉁칠 영수증 두 개를 골라 주세요";
        for (Promise p : List.of(a, b)) {
            if (p.issuerId() != me && (p.receiverId() == null || p.receiverId() != me)) return "퉁칠 영수증 두 개를 골라 주세요";
            if (p.hidden() || !"ACTIVE".equals(p.status())) return "진행 중인 약속끼리만 퉁칠 수 있어요";
            if (p.receiverId() == null) return "퉁치기는 둘 다 가입한 사이에서만 할 수 있어요";
        }
        if (!key(a, me).equals(key(b, me))) return "같은 사람과의 약속끼리만 퉁칠 수 있어요";
        if (iGive(a, me) == iGive(b, me)) return "내가 쏘는 약속 하나와 받는 약속 하나를 골라 주세요";
        return null;
    }
}
