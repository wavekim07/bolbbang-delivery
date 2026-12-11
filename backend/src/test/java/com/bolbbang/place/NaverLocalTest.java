package com.bolbbang.place;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class NaverLocalTest {
    // 공식 문서의 응답 모양을 따라 만든 예시
    private static final String SAMPLE = """
        {"lastBuildDate":"Fri, 11 Dec 2026 20:00:00 +0900","total":2,"start":1,"display":2,
         "items":[
          {"title":"학교앞 <b>삼겹살</b>","link":"https://example.com","category":"한식&gt;육류,고기요리",
           "description":"","telephone":"","address":"경기도 포천시 선단동 1","roadAddress":"경기도 포천시 호국로 1","mapx":"1272000000","mapy":"378000000"},
          {"title":"Tom &amp; Jerry","link":"javascript:alert(1)","category":"카페","description":"","telephone":"",
           "address":"","roadAddress":"","mapx":"0","mapy":"0"}]}
        """;

    @Test
    void 응답을_장소로_바꾸고_태그와_특수문자를_정리() throws Exception {
        List<NaverLocal.Place> ps = NaverLocal.parse(SAMPLE);
        assertEquals(2, ps.size());
        assertEquals("학교앞 삼겹살", ps.get(0).name());
        assertEquals("한식>육류,고기요리", ps.get(0).category());
        assertEquals("https://example.com", ps.get(0).link());
        assertEquals("Tom & Jerry", ps.get(1).name());
        assertEquals("", ps.get(1).link()); // javascript: 링크는 버림
    }

    @Test
    void 결과가_없으면_빈_목록() throws Exception {
        assertEquals(0, NaverLocal.parse("{\"total\":0,\"items\":[]}").size());
    }

    @Test
    void 형식이_다르면_오류() {
        assertThrows(NaverLocal.Upstream.class, () -> NaverLocal.parse("[1,2]"));
    }
}
