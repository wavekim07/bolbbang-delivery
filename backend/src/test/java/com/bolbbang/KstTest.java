package com.bolbbang;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bolbbang.util.Kst;
import org.junit.jupiter.api.Test;

class KstTest {
    @Test
    void 시간대는_서울() {
        assertEquals("Asia/Seoul", Kst.ZONE.getId());
    }
}
