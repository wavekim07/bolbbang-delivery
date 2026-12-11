package com.bolbbang.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class DbInitListenerTest {
    @Test
    void 스키마는_테이블_8개_문장으로_나뉨() throws Exception {
        List<String> sqls = DbInitListener.statements("/db/schema.sql");
        assertEquals(8, sqls.size());
        assertTrue(sqls.stream().allMatch(s -> s.startsWith("CREATE TABLE")));
    }

    @Test
    void 기본_데이터는_INSERT_2개() throws Exception {
        List<String> sqls = DbInitListener.statements("/db/seed.sql");
        assertEquals(2, sqls.size());
    }
}
