package com.bolbbang.promise;

import com.bolbbang.promise.PromiseDao.Promise;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 영수증함(F8) 목록 만들기: 상태 계산 + 정렬 (확인 필요 → 날짜 가까운 순 → 최근 발행 순) */
public final class Inbox {
    private Inbox() {}

    public record Item(Promise p, String state, String group, long days) {}

    public static List<Item> build(List<Promise> list, LocalDateTime now) {
        List<Item> items = new ArrayList<>();
        for (Promise p : list) {
            LocalDateTime from = p.acceptedAt() != null ? p.acceptedAt() : p.createdAt();
            long days = ChronoUnit.DAYS.between(from.toLocalDate(), now.toLocalDate());
            items.add(new Item(p, ReceiptView.state(p, now), ReceiptView.group(p, now), days));
        }
        items.sort(ORDER);
        return items;
    }

    static final Comparator<Item> ORDER = Comparator
            .comparingInt((Item i) -> "확인 필요".equals(i.state()) ? 0 : 1)
            .thenComparing(i -> i.p().dueDate(), Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing((Item i) -> i.p().createdAt(), Comparator.reverseOrder());

    /** 화면에 보낼 모양 (me 기준으로 상대 이름·누가 쏘는지) */
    public static Map<String, Object> view(Item i, long me) {
        Promise p = i.p();
        boolean iIssued = p.issuerId() == me;
        String other = iIssued ? p.receiverName() : p.issuerName();
        // 쏘는 사람: GIVE면 보낸 사람, TAKE면 받은 사람
        boolean iGive = "GIVE".equals(p.direction()) == iIssued;
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.id());
        m.put("content", p.content());
        m.put("templateKind", p.templateKind());
        m.put("other", other);
        m.put("iGive", iGive);
        m.put("iIssued", iIssued);
        m.put("dueDate", p.dueDate() == null ? null : p.dueDate().toString());
        m.put("dueLabel", ReceiptView.date(p.dueDate()));
        m.put("placeNote", p.placeNote());
        m.put("status", p.status());
        m.put("state", i.state());
        m.put("group", i.group());
        m.put("days", i.days());
        m.put("stampWord", ReceiptView.stampWord(p, com.bolbbang.util.Kst.now()));
        m.put("stampDate", ReceiptView.stampDate(p));
        return m;
    }
}
