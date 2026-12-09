package com.bolbbang.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** 서버가 어느 나라에서 돌든 "오늘"과 "지금"은 한국 시간으로 계산 */
public final class Kst {
    private Kst() {}

    public static final ZoneId ZONE = ZoneId.of("Asia/Seoul");

    public static LocalDate today() {
        return LocalDate.now(ZONE);
    }

    public static LocalDateTime now() {
        return LocalDateTime.now(ZONE);
    }
}
