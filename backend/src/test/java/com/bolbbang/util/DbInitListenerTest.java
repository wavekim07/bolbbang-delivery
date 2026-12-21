package com.bolbbang.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class DbInitListenerTest {
    @Test
    void 스키마는_테이블_10개_문장으로_나뉨() throws Exception {
        List<String> sqls = DbInitListener.statements("/db/schema.sql");
        assertEquals(10, sqls.size());
        assertTrue(sqls.stream().allMatch(s -> s.startsWith("CREATE TABLE")));
    }

    @Test
    void 기본_데이터는_INSERT_2개() throws Exception {
        List<String> sqls = DbInitListener.statements("/db/seed.sql");
        assertEquals(2, sqls.size());
    }

    @Test
    void 이전_DB용_추가_문장은_나중에_만든_테이블만() throws Exception {
        List<String> sqls = DbInitListener.statements("/db/migrate.sql");
        assertEquals(2, sqls.size());
        assertTrue(sqls.get(0).contains("login_tokens"));
        assertTrue(sqls.get(1).contains("notice_seen"));
        assertTrue(sqls.stream().allMatch(q -> q.startsWith("CREATE TABLE IF NOT EXISTS")));
    }
}
