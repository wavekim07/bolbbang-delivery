<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>볼빵빵 배달부 · 쏙 넣었어요!</title>
  <%-- 카톡 미리보기 (OG 태그). 실제 내용은 수령 기능 만들 때 채움 --%>
  <meta property="og:title" content="[볼빵빵 배달부] 영수증을 쏙 넣어 왔어요">
  <meta property="og:description" content="가벼운 약속을 영수증으로 챙기는 서비스">
  <style>
    body{margin:0;background:#f6efe3;font-family:"Noto Sans KR",system-ui,sans-serif;color:#3a2a1e}
    .phone{max-width:440px;min-height:100vh;margin:0 auto;background:#fffaf2;padding:40px 18px;text-align:center}
    .muted{color:#8a7766;font-size:14px}
  </style>
</head>
<body>
<div class="phone">
  <h1>쏙 넣었어요!</h1>
  <p class="muted">영수증 번호 <c:out value="${code}"/> · 수령 화면(W1)은 곧 만들어요</p>
</div>
</body>
</html>
