package com.bolbbang.auth;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LoginLimiterTest {
    @Test
    void 열분안에_다섯번_틀리면_막고_지나면_풀림() {
        LoginLimiter l = new LoginLimiter();
        for (int i = 0; i < 4; i++) l.fail("Pado", i * 1000L);
        assertFalse(l.blocked("pado", 5000));
        l.fail("pado", 5000);
        assertTrue(l.blocked("PADO ", 6000));                          // 대소문자·공백 무시
        assertFalse(l.blocked("pado", LoginLimiter.WINDOW_MS + 6000));  // 10분 지나면 풀림
        l.success("pado");
        assertFalse(l.blocked("pado", 7000));
    }
}
