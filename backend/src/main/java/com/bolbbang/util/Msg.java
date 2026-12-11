package com.bolbbang.util;

import java.util.Map;

/** 오류 응답 모양을 하나로 맞춤: { "message": "..." } */
public final class Msg {
    private Msg() {}

    public static Map<String, Object> of(String message) {
        return Map.of("message", message);
    }
}
