package com.bolbbang.auth;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 로그인 시도 제한 (12-21): 같은 아이디로 10분 안에 5번 틀리면 10분 동안 막음.
 * 비밀번호 대입 공격을 늦추는 용도. 서버 메모리에만 두어서 재시작하면 초기화됨(보고서 한계).
 */
public final class LoginLimiter {
    static final int MAX_FAILS = 5;
    static final long WINDOW_MS = 10 * 60 * 1000L;
    private final Map<String, Deque<Long>> fails = new ConcurrentHashMap<>();

    private static String key(String loginId) {
        return loginId == null ? "" : loginId.strip().toLowerCase();
    }

    /** 지금 막혀 있으면 true */
    public boolean blocked(String loginId, long now) {
        Deque<Long> d = fails.get(key(loginId));
        if (d == null) return false;
        synchronized (d) {
            while (!d.isEmpty() && now - d.peekFirst() > WINDOW_MS) d.pollFirst();
            return d.size() >= MAX_FAILS;
        }
    }

    public void fail(String loginId, long now) {
        Deque<Long> d = fails.computeIfAbsent(key(loginId), k -> new ArrayDeque<>());
        synchronized (d) {
            d.addLast(now);
            while (d.size() > MAX_FAILS) d.pollFirst();
        }
    }

    public void success(String loginId) {
        fails.remove(key(loginId));
    }
}
