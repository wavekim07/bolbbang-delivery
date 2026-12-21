<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- F6 수령 페이지. W1(수령 대기) / W2(받은 뒤) / 반송·취소를 상태에 따라 보여 줌. 사용자 글자는 모두 c:out으로 이스케이프 --%>
<c:set var="who"><c:out value="${r.issuerName}"/></c:set>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="robots" content="noindex">
  <meta name="referrer" content="no-referrer">
  <title>볼빵빵 배달부 · 쏙 넣었어요!</title>
  <%-- 카톡 미리보기 (OG 태그) --%>
  <meta property="og:type" content="website">
  <meta property="og:title" content="[볼빵빵 배달부] ${who}님의 영수증을 쏙 넣어 왔어요">
  <meta property="og:description" content="<c:out value='${r.content}'/> · 눌러서 받아 주세요">
  <meta property="og:image" content="<c:out value='${base}'/>/squirrel/run.png">
  <%@ include file="_style.jspf" %>
</head>
<body>
<svg width="0" height="0" style="position:absolute" aria-hidden="true"><filter id="wobble"><feTurbulence type="fractalNoise" baseFrequency=".035" numOctaves="2" seed="7"/><feDisplacementMap in="SourceGraphic" scale="3.2"/></filter></svg>
<div class="phone">
<c:choose>
  <%-- 반송 / 취소: 받을 수 없음 --%>
  <c:when test="${r.returned}">
    <div class="scene sq-center "><img class="scene-bg" src="/scenes/road.svg" alt=""><div class="scene-sq"><img class="sq worry" src="/squirrel/worry.png" alt="걱정하는 다람쥐"><span class="bubble sketch">도로 가져왔어요…</span></div></div>
    <h1>반송됐어요</h1>
    <p class="muted">${who}님의 영수증을 ${r.returnUntil}까지 아무도 받지 않아 다람쥐가 다시 가져갔어요.</p>
  </c:when>
  <c:when test="${r.status == 'CANCELED'}">
    <div class="scene sq-center "><img class="scene-bg" src="/scenes/road.svg" alt=""><div class="scene-sq"><img class="sq worry" src="/squirrel/worry.png" alt="걱정하는 다람쥐"></div></div>
    <h1>보낸 사람이 취소했어요</h1>
    <p class="muted">${who}님이 이 영수증 보내기를 취소했어요.</p>
  </c:when>

  <%-- W1: 수령 대기 --%>
  <c:when test="${r.status == 'PENDING'}">
    <%-- 받는 사람 집 앞에 도착 → "퉤!" 하고 영수증을 꺼냄 --%>
    <div class="scene sq-center arrive"><img class="scene-bg" src="/scenes/door.svg" alt=""><div class="scene-sq"><img class="sq run" src="/squirrel/run.png" alt="영수증을 배달하는 다람쥐"><c:if test="${not mine}"><span class="bubble sketch spit">퉤!</span></c:if></div></div>
    <h1>쏙 넣었어요!</h1>
    <p class="muted">${who}님의 영수증을 볼에 넣어 왔어요</p>
    <p class="muted small">
      <c:choose>
        <c:when test="${r.give}">${who}님이 쏘는 약속이에요.</c:when>
        <c:otherwise>${who}님이 받기로 한 약속이에요.</c:otherwise>
      </c:choose>
      받으면 둘 다 영수증을 갖게 돼요.
    </p>
    <%@ include file="_receipt.jspf" %>
    <c:choose>
      <c:when test="${mine}">
        <p class="muted">내가 보낸 영수증이에요. 이 링크를 상대에게 보내 주세요.</p>
      </c:when>
      <c:otherwise>
        <p class="to">${who}님이 <b><c:out value="${r.receiverName}"/></b>님 앞으로 보낸 영수증이에요</p>
        <form method="post" action="/r/${code}">
          <c:if test="${not empty error}"><p class="warn" role="alert"><c:out value="${error}"/></p></c:if>
          <button class="btn primary" name="choice" value="ACTIVE">약속으로 남기기</button>
          <button class="btn" name="choice" value="GREETING">인사로만 남기기</button>
          <button class="btn ghost" name="choice" value="DECLINED">이번엔 받지 않기</button>
        </form>
        <p class="muted small">내게 온 게 아니면 "이번엔 받지 않기"를 눌러 주세요 (이름은 보낸 사람이 적은 거예요)</p>
        <p class="muted small">반송 기한: ${r.returnUntil}까지 · 앱 설치·가입 없이 답할 수 있어요</p>
      </c:otherwise>
    </c:choose>
  </c:when>

  <%-- W2: 받은 뒤 (같은 링크로 다시 들어와도 이 화면) --%>
  <c:when test="${r.status == 'ACTIVE'}">
    <div class="scene sq-center"><img class="scene-bg" src="/scenes/door.svg" alt=""><div class="scene-sq"><img class="sq yay" src="/squirrel/yay.png" alt="기뻐하는 다람쥐"></div>
      <%-- 방금 받았을 때만 도토리가 톡톡 떨어짐 --%>
      <c:if test="${param.just == '1'}"><div class="acorns" aria-hidden="true"><i>🌰</i><i>🌰</i><i>🌰</i><i>🌰</i><i>🌰</i><i>🌰</i><i>🌰</i><i>🌰</i><i>🌰</i><i>🌰</i></div></c:if>
    </div>
    <h1>도장 쾅! 약속 됐어요</h1>
    <p class="muted">이 링크로 다시 들어오면 약속 상태를 볼 수 있어요.</p>
    <c:choose>
      <c:when test="${param.answered == 'approved'}"><p class="notice">수락했어요. 영수증에 바로 반영됐어요.</p></c:when>
      <c:when test="${param.answered == 'rejected'}"><p class="notice">거절했어요. 약속은 그대로예요.</p></c:when>
      <c:when test="${param.answered == 'stale'}"><p class="notice">이미 처리됐거나 취소된 제안이에요.</p></c:when>
    </c:choose>
    <%@ include file="_receipt.jspf" %>
    <%-- F7: 보낸 사람의 제안에 비회원도 이 링크에서 답함 --%>
    <c:if test="${not empty w}">
      <div class="proposal">
        <c:choose>
          <c:when test="${w.app}">
            <b>⏳ <c:out value="${w.proposerName}"/>님의 제안: <c:out value="${w.text}"/></b>
            <p class="muted small">퉁치기는 둘 다 가입한 사이의 기능이라 볼빵빵 배달부 앱의 잔고에서 답할 수 있어요</p>
          </c:when>
          <c:when test="${w.byIssuer}">
            <b>⏳ <c:out value="${w.proposerName}"/>님의 제안: "<c:out value="${w.text}"/>"</b>
            <c:if test="${not empty w.memo}"><p class="quote">“<c:out value="${w.memo}"/>”</p></c:if>
            <c:if test="${not empty error}"><p class="warn"><c:out value="${error}"/></p></c:if>
            <form method="post" action="/r/${code}" class="row2">
              <input type="hidden" name="proposalId" value="${w.id}">
              <button class="btn primary" name="answer" value="approve">수락</button>
              <button class="btn" name="answer" value="reject">거절</button>
            </form>
            <p class="muted small">가입하지 않아도 이 링크에서 답할 수 있어요</p>
          </c:when>
          <c:otherwise>
            <b>⏳ 내 제안: "<c:out value="${w.text}"/>"</b>
            <p class="muted small"><c:out value="${r.issuerName}"/>님의 답을 기다려요</p>
          </c:otherwise>
        </c:choose>
      </div>
    </c:if>
  </c:when>
  <c:when test="${r.status == 'GREETING'}">
    <div class="scene sq-center "><img class="scene-bg" src="/scenes/door.svg" alt=""><div class="scene-sq"><img class="sq idle" src="/squirrel/idle.png" alt="다람쥐"><span class="bubble sketch">고마워요!</span></div></div>
    <h1>인사로 남겼어요</h1>
    <p class="muted">마음만 고맙게 받았어요. 약속 장부에는 들어가지 않아요.</p>
    <%@ include file="_receipt.jspf" %>
  </c:when>
  <c:when test="${r.status == 'DECLINED'}">
    <div class="scene sq-center "><img class="scene-bg" src="/scenes/road.svg" alt=""><div class="scene-sq"><img class="sq idle" src="/squirrel/idle.png" alt="다람쥐"><span class="bubble sketch">다음에 또 올게요</span></div></div>
    <h1>이번엔 받지 않았어요</h1>
    <p class="muted">다람쥐가 영수증을 다시 가져갔어요.</p>
  </c:when>
  <c:otherwise>
    <div class="scene sq-center "><img class="scene-bg" src="/scenes/door.svg" alt=""><div class="scene-sq"><img class="sq idle" src="/squirrel/idle.png" alt="다람쥐"></div></div>
    <h1><c:out value="${r.state}"/></h1>
    <%@ include file="_receipt.jspf" %>
  </c:otherwise>
</c:choose>
  <div class="foot"><a href="/">볼빵빵 배달부 앱으로 내 영수증 모아 보기 (가입, 선택)</a></div>
  <%-- F7 신고: 모르는 사람이 보냈거나 불쾌한 내용일 때. 관리자(W3)가 숨김/기각 --%>
  <c:if test="${not empty code}">
    <c:choose>
      <c:when test="${param.reported == '1'}"><p class="muted small">신고가 접수됐어요. 관리자가 확인할게요.</p></c:when>
      <c:otherwise>
        <details class="report">
          <summary>이 영수증 신고하기</summary>
          <form method="post" action="/r/${code}">
            <button class="btn ghost" name="report" value="불쾌한 표현">불쾌한 표현</button>
            <button class="btn ghost" name="report" value="모르는 사람">모르는 사람이 보냄</button>
            <button class="btn ghost" name="report" value="스팸·광고">스팸·광고</button>
          </form>
        </details>
      </c:otherwise>
    </c:choose>
  </c:if>
</div>
</body>
</html>
