package com.bolbbang.place;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 네이버 지역 검색 (NAVER API HUB, 외부 Open API).
 * 문서: https://api.ncloud-docs.com/docs/naver-api-hub-search-local
 *  GET https://naverapihub.apigw.ntruss.com/search/v1/local?query=..&display=5
 *  헤더 X-NCP-APIGW-API-KEY-ID(Client ID), X-NCP-APIGW-API-KEY(Client Secret)
 * 키는 환경변수 NAVER_CLIENT_ID / NAVER_CLIENT_SECRET 에서만 읽음 (코드·GitHub에 쓰지 않음).
 * 결과는 DB에 저장하지 않고, 같은 검색어는 10분 동안만 메모리에 임시로 둠 (호출 수 절약).
 */
public class NaverLocal {

    public record Place(String name, String category, String address, String roadAddress, String link) {}

    /** 키가 없을 때 */
    public static class NotConfigured extends Exception {}

    /** 네이버 쪽 오류·시간 초과 */
    public static class Upstream extends Exception {
        public Upstream(String msg) { super(msg); }
    }

    private static final String DEFAULT_URL = "https://naverapihub.apigw.ntruss.com/search/v1/local";
    private static final Duration TTL = Duration.ofMinutes(10);
    private static final int MAX_CACHE = 500;

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
    private final Map<String, Cached> cache = new ConcurrentHashMap<>();

    private record Cached(List<Place> places, long until) {}

    private static String env(String k) {
        String v = System.getenv(k);
        return v == null || v.isBlank() ? null : v.strip();
    }

    public List<Place> search(String query) throws NotConfigured, Upstream, InterruptedException {
        String id = env("NAVER_CLIENT_ID");
        String secret = env("NAVER_CLIENT_SECRET");
        if (id == null || secret == null) throw new NotConfigured();

        String key = query.toLowerCase();
        Cached c = cache.get(key);
        if (c != null && c.until() > System.currentTimeMillis()) return c.places();

        String base = env("NAVER_LOCAL_URL") != null ? env("NAVER_LOCAL_URL") : DEFAULT_URL; // 테스트용으로만 바꿈
        URI uri = URI.create(base + "?query=" + URLEncoder.encode(query, StandardCharsets.UTF_8) + "&display=5&sort=random");
        HttpRequest req = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(5))
                .header("X-NCP-APIGW-API-KEY-ID", id)
                .header("X-NCP-APIGW-API-KEY", secret)
                .GET().build();
        HttpResponse<String> res;
        try {
            res = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new Upstream("연결 실패: " + e.getClass().getSimpleName());
        }
        if (res.statusCode() != 200) {
            // 오류 본문에 키가 들어 있지 않으므로 앞부분만 로그용으로 남김
            String body = res.body() == null ? "" : res.body();
            throw new Upstream("HTTP " + res.statusCode() + " " + body.substring(0, Math.min(200, body.length())));
        }
        List<Place> places = parse(res.body());
        if (cache.size() > MAX_CACHE) cache.clear();
        cache.put(key, new Cached(places, System.currentTimeMillis() + TTL.toMillis()));
        return places;
    }

    /** 응답 JSON → 장소 목록. title의 <b> 강조 태그와 HTML 특수문자를 일반 글자로 바꿈 */
    static List<Place> parse(String json) throws Upstream {
        List<Place> out = new ArrayList<>();
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonArray items = root.has("items") ? root.getAsJsonArray("items") : new JsonArray();
            for (JsonElement el : items) {
                JsonObject o = el.getAsJsonObject();
                out.add(new Place(clean(str(o, "title")), clean(str(o, "category")), clean(str(o, "address")),
                        clean(str(o, "roadAddress")), safeLink(str(o, "link"))));
            }
        } catch (RuntimeException e) {
            throw new Upstream("응답 형식이 다름");
        }
        return out;
    }

    private static String str(JsonObject o, String k) {
        return o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsString() : "";
    }

    static String clean(String s) {
        return s.replaceAll("<[^>]*>", "")
                .replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"")
                .replace("&#39;", "'").replace("&amp;", "&").strip();
    }

    /** http/https 주소만 링크로 씀 (javascript: 같은 주소 차단) */
    static String safeLink(String s) {
        String t = s == null ? "" : s.strip();
        return t.startsWith("https://") || t.startsWith("http://") ? t : "";
    }
}
