<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- W3 관리자 문: 로그인 안 했거나 관리자가 아니면 이 화면 --%>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="robots" content="noindex">
  <title>볼빵빵 우체국 사무실</title>
  <%@ include file="_style.jspf" %>
</head>
<body>
<svg width="0" height="0" style="position:absolute" aria-hidden="true"><filter id="wobble"><feTurbulence type="fractalNoise" baseFrequency=".035" numOctaves="2" seed="7"/><feDisplacementMap in="SourceGraphic" scale="3.2"/></filter></svg>
<div class="phone">
  <div class="scene sq-center"><img class="scene-bg" src="/scenes/office.svg" alt=""><div class="scene-sq"><img class="sq worry" src="/squirrel/worry.png" alt="문을 지키는 다람쥐"><span class="bubble sketch">직원만!</span></div></div>
  <c:choose>
    <c:when test="${gate == 'login'}">
      <h1>사무실 문이 잠겨 있어요</h1>
      <p class="muted">관리자 계정으로 로그인하면 들어갈 수 있어요.</p>
      <p class="foot"><a class="btn primary" href="/login?next=<c:out value='${next}'/>">로그인하러 가기</a></p>
    </c:when>
    <c:otherwise>
      <h1>여긴 직원만 들어와요</h1>
      <p class="muted">이 계정은 관리자가 아니에요.</p>
      <p class="foot"><a class="btn" href="/">우체국 앱으로 돌아가기</a></p>
    </c:otherwise>
  </c:choose>
</div>
</body>
</html>
