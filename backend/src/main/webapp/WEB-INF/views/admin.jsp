<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- W3 관리자 "볼빵빵 우체국 사무실": 신고함(F15) · 통계(F16) · 설정(F17). 사용자 글자는 모두 c:out으로 이스케이프 --%>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="robots" content="noindex">
  <title>볼빵빵 우체국 사무실 · 관리자</title>
  <%@ include file="_admin_style.jspf" %>
</head>
<body>
<svg width="0" height="0" style="position:absolute" aria-hidden="true"><filter id="wobble"><feTurbulence type="fractalNoise" baseFrequency=".035" numOctaves="2" seed="7"/><feDisplacementMap in="SourceGraphic" scale="3.2"/></filter></svg>
<div class="desk">
  <header class="top">
    <img src="/squirrel/idle.png" alt="사무실을 지키는 다람쥐">
    <div><h1>볼빵빵 우체국 사무실</h1></div>
    <div class="who">관리자 <b><c:out value="${adminName}"/></b> · <a href="/">우체국 앱으로</a></div>
  </header>
  <nav class="tabs">
    <a href="/admin/reports" class="${tab == 'reports' ? 'on' : ''}">🚩 신고함</a>
    <a href="/admin/stats" class="${tab == 'stats' ? 'on' : ''}">📊 통계</a>
    <a href="/admin/settings" class="${tab == 'settings' ? 'on' : ''}">⚙️ 설정</a>
  </nav>
  <main class="sheet">
    <c:choose>
      <c:when test="${done == 'hide'}"><p class="notice">숨겼어요. 이제 아무도 이 영수증을 볼 수 없어요</p></c:when>
      <c:when test="${done == 'dismiss'}"><p class="notice">기각했어요. 영수증은 그대로 보여요</p></c:when>
      <c:when test="${done == 'show'}"><p class="notice">다시 보이게 했어요</p></c:when>
      <c:when test="${done == 'days'}"><p class="notice">기준일을 바꿨어요. 지금부터 보내는 영수증에 적용돼요</p></c:when>
      <c:when test="${done == 'add'}"><p class="notice">새 약속 종류를 추가했어요</p></c:when>
      <c:when test="${done == 'edit' || done == 'toggle' || done == 'move'}"><p class="notice">저장했어요</p></c:when>
      <c:when test="${done == 'demo'}"><p class="notice">체험 계정을 처음 상태로 되돌렸어요. 체험 계정으로 로그인했던 곳은 모두 로그아웃됐어요</p></c:when>
      <c:when test="${err == 'demo'}"><p class="notice err">확인 칸에 “되돌리기”라고 적어야 실행돼요</p></c:when>
      <c:when test="${err == 'nodemo'}"><p class="notice err">체험 계정(demo·demo_minsu·demo_jieun)이 없어요. Railway 변수 DEMO_PASSWORD를 넣고 다시 배포하면 생겨요</p></c:when>
      <c:when test="${err == 'days'}"><p class="notice err">삼켜지는 날은 1~365일, 반송은 1~30일로 적어 주세요</p></c:when>
      <c:when test="${err == 'template'}"><p class="notice err">이름은 1~30자, 기본 문구는 100자까지예요</p></c:when>
      <c:when test="${not empty err}"><p class="notice err">처리하지 못했어요. 새로고침한 뒤 다시 해 주세요</p></c:when>
    </c:choose>

<%-- ───────── F15 신고함 ───────── --%>
<c:if test="${tab == 'reports'}">
    <p class="lead">받은 사람이 링크 화면에서 신고한 영수증이에요. 같은 영수증에 온 신고는 한 줄로 묶었어요. 처리하지 않은 것부터 보여요.</p>
    <c:if test="${empty reported}">
      <div class="empty"><img src="/squirrel/yay.png" alt=""><p>신고가 하나도 없어요. 평화로운 우체국이에요!</p></div>
    </c:if>
    <c:forEach var="r" items="${reported}">
      <div class="case sketch ${r.openCount == 0 ? 'closed' : ''}">
        <div>
          <div class="what">“<c:out value="${r.content}"/>”</div>
          <div class="meta">
            <c:out value="${r.issuerName}"/> → <c:out value="${r.receiverName}"/> · 영수증 No.${r.promiseId} · 마지막 신고 ${r.lastAtText()}
          </div>
          <c:forEach var="why" items="${fn:split(r.reasons, ',')}"><span class="tag"><c:out value="${fn:trim(why)}"/></span></c:forEach>
          <span class="meta">신고 ${r.totalCount}건</span>
        </div>
        <div class="acts">
          <c:choose>
            <c:when test="${r.openCount > 0}"><span class="state open">미처리 ${r.openCount}</span></c:when>
            <c:when test="${r.hidden}"><span class="state hidden">숨김</span></c:when>
            <c:otherwise><span class="state dismissed">기각</span></c:otherwise>
          </c:choose>
          <c:if test="${r.openCount > 0 && !r.hidden}">
            <details class="confirm">
              <summary class="btn red">숨기기</summary>
              <form method="post" action="/admin/reports">
                <input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="promiseId" value="${r.promiseId}">
                <button class="btn red" name="action" value="hide">정말 숨겨요 (모두에게서)</button>
              </form>
            </details>
          </c:if>
          <c:if test="${r.openCount > 0}">
            <form method="post" action="/admin/reports">
              <input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="promiseId" value="${r.promiseId}">
              <button class="btn" name="action" value="dismiss">기각</button>
            </form>
          </c:if>
          <c:if test="${r.hidden}">
            <form method="post" action="/admin/reports">
              <input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="promiseId" value="${r.promiseId}">
              <button class="btn small" name="action" value="show">다시 보이기</button>
            </form>
          </c:if>
        </div>
      </div>
    </c:forEach>
</c:if>

<%-- ───────── F16 통계 ───────── --%>
<c:if test="${tab == 'stats'}">
    <div class="tiles">
      <div class="tile sketch"><div class="n">${s.members()}</div><div class="l">회원</div></div>
      <div class="tile sketch"><div class="n">${s.promises()}</div><div class="l">발행된 영수증</div></div>
      <div class="tile sketch"><div class="n">${s.spitRate()}%</div><div class="l">삼켜진 뒤 다시 꺼낸 비율 (${s.spitOut()}/${s.gulpedEver()})</div></div>
      <div class="tile sketch"><div class="n" style="color:${s.openReports() > 0 ? 'var(--cap)' : 'inherit'}">${s.openReports()}</div><div class="l">처리 안 한 신고</div></div>
    </div>

    <div class="card sketch">
      <h2>최근 14일 발행</h2>
      <p class="sub">하루에 보낸 영수증 수 · 막대에 마우스를 올리면 날짜와 개수가 보여요</p>
      <div class="days" role="img" aria-label="최근 14일 날짜별 발행 수">
        <c:forEach var="d" items="${s.last14()}" varStatus="st">
          <div class="col ${st.last ? 'today' : ''}" title="${d[2]}월 ${d[0]}일: ${d[1]}건">
            <b style="bottom:calc(${d[1] * 100 / s.maxDay()}% + 2px)">${d[1] > 0 ? d[1] : ''}</b>
            <span style="height:${d[1] * 100 / s.maxDay()}%"></span>
          </div>
        </c:forEach>
      </div>
      <div class="daylabels"><c:forEach var="d" items="${s.last14()}" varStatus="st"><span>${st.last ? '오늘' : d[0]}</span></c:forEach></div>
    </div>

    <div class="grid2">
      <div class="card sketch">
        <h2>영수증 상태</h2>
        <p class="sub">지금 각 상태에 있는 영수증 수</p>
        <c:set var="maxSt" value="1"/>
        <c:forEach var="e" items="${s.byStatus()}"><c:if test="${e.value > maxSt}"><c:set var="maxSt" value="${e.value}"/></c:if></c:forEach>
        <c:forEach var="e" items="${s.byStatus()}">
          <div class="hbar" title="${e.value}건">
            <span><c:choose>
              <c:when test="${e.key == 'PENDING'}">수령 대기</c:when><c:when test="${e.key == 'ACTIVE'}">진행 중</c:when>
              <c:when test="${e.key == 'DONE'}">지켰어요</c:when><c:when test="${e.key == 'GREETING'}">인사로만</c:when>
              <c:when test="${e.key == 'DECLINED'}">받지 않음</c:when><c:when test="${e.key == 'CLOSED'}">끝냄</c:when>
              <c:when test="${e.key == 'SETTLED'}">퉁침</c:when><c:otherwise>보내기 취소</c:otherwise>
            </c:choose></span>
            <span class="track"><span class="fill" style="width:${e.value * 100 / maxSt}%"></span></span>
            <span class="v">${e.value}</span>
          </div>
        </c:forEach>
      </div>
      <div class="card sketch">
        <h2>삼켜버렸어요</h2>
        <p class="sub">받은 뒤 기준일이 지나도록 날짜를 안 잡은 약속이 “삼켜짐”이에요</p>
        <p style="margin:6px 0"><span class="big">${s.gulpedEver()}</span> 건이 한 번이라도 삼켜졌고</p>
        <p style="margin:6px 0"><span class="big">${s.spitOut()}</span> 건을 “퉤!” 꺼내서 날짜를 잡았어요</p>
        <p class="sub">다시 꺼낸 비율 ${s.spitRate()}% · 이 서비스가 바라는 숫자예요(흐지부지된 약속이 다시 잡히는 것)</p>
      </div>
    </div>

    <div class="card sketch">
      <h2>약속 종류별</h2>
      <p class="sub">수령률 = 보내기 취소를 뺀 영수증 중 받은 사람이 답한 비율 · 인사로만 = 답한 것 중 “인사로만 받기” 비율</p>
      <table>
        <thead><tr><th>종류</th><th class="r">발행</th><th class="r">취소</th><th class="r">답함</th><th class="r">수령률</th><th class="r">인사로만</th></tr></thead>
        <tbody>
        <c:forEach var="k" items="${s.kinds()}">
          <tr>
            <td class="${k.active() ? '' : 'off'}"><c:out value="${k.title()}"/></td>
            <td class="r">${k.issued()}</td><td class="r">${k.canceled()}</td><td class="r">${k.received()}</td>
            <td class="r">${k.receiveRate()}%</td><td class="r">${k.greetingRate()}%</td>
          </tr>
        </c:forEach>
        </tbody>
      </table>
    </div>
</c:if>

<%-- ───────── F17 설정 ───────── --%>
<c:if test="${tab == 'settings'}">
    <div class="card sketch">
      <h2>기준일</h2>
      <p class="sub">영수증마다 보낼 때의 값이 복사돼 저장돼요. 바꾸면 <b>지금부터 보내는 영수증</b>에만 적용되고, 이미 보낸 영수증은 그대로예요.</p>
      <form method="post" action="/admin/settings" class="row">
        <input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="op" value="days">
        <label>날짜 없이 며칠 지나면 삼켜버렸어요
          <span><input type="number" name="gulp" min="1" max="365" required value="<c:out value='${settings.GULP_DAYS}'/>"> 일</span></label>
        <label>아무도 안 받으면 며칠 뒤 반송
          <span><input type="number" name="ret" min="1" max="30" required value="<c:out value='${settings.RETURN_DAYS}'/>"> 일</span></label>
        <button class="btn red">저장</button>
        <span class="sub" style="margin:0 0 6px">마지막 변경 <c:out value="${settings.GULP_DAYS_AT}"/></span>
      </form>
    </div>

    <div class="card sketch">
      <h2>약속 종류 (발행 첫 화면의 우표)</h2>
      <p class="sub">끄면 발행 화면에서만 안 보이고, 이미 보낸 영수증은 그대로예요. 이름을 바꿔도 이미 보낸 영수증 글은 바뀌지 않아요.</p>
      <table class="tpl">
        <thead><tr><th>순서</th><th>그림</th><th>이름 · 기본 문구</th><th class="r">쓰인 수</th><th></th></tr></thead>
        <tbody>
        <c:forEach var="t" items="${templates}" varStatus="st">
          <tr>
            <td class="ord">
              <form method="post" action="/admin/settings" style="display:inline"><input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="op" value="move"><input type="hidden" name="id" value="${t.id()}"><button class="btn small" name="dir" value="up" ${st.first ? 'disabled' : ''} aria-label="위로">▲</button></form>
              <form method="post" action="/admin/settings" style="display:inline"><input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="op" value="move"><input type="hidden" name="id" value="${t.id()}"><button class="btn small" name="dir" value="down" ${st.last ? 'disabled' : ''} aria-label="아래로">▼</button></form>
            </td>
            <td><c:out value="${kinds[t.kind()] != null ? fn:substringBefore(kinds[t.kind()], ' ') : '✏️'}"/></td>
            <td>
              <form method="post" action="/admin/settings" class="row" style="flex-wrap:nowrap">
                <input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="op" value="edit"><input type="hidden" name="id" value="${t.id()}">
                <input type="text" name="title" maxlength="30" required value="<c:out value='${t.title()}'/>" aria-label="이름" style="max-width:120px" class="${t.active() ? '' : 'off'}">
                <input type="text" name="text" maxlength="100" value="<c:out value='${t.defaultText()}'/>" aria-label="기본 문구" placeholder="기본 문구 (비워도 돼요)">
                <button class="btn small">저장</button>
              </form>
            </td>
            <td class="r">${t.used()}</td>
            <td>
              <form method="post" action="/admin/settings"><input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="op" value="toggle"><input type="hidden" name="id" value="${t.id()}">
                <button class="btn small ${t.active() ? '' : 'red'}">${t.active() ? '끄기' : '켜기'}</button></form>
            </td>
          </tr>
        </c:forEach>
        </tbody>
      </table>
      <h3 style="font-size:20px;margin:18px 0 8px">새 약속 종류 추가</h3>
      <form method="post" action="/admin/settings" class="row">
        <input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="op" value="add">
        <label>그림
          <select name="kind"><c:forEach var="k" items="${kinds}"><option value="${k.key}"><c:out value="${k.value}"/></option></c:forEach></select></label>
        <label>이름 <input type="text" name="title" maxlength="30" required placeholder="예: 영화"></label>
        <label style="flex:1">기본 문구 <input type="text" name="text" maxlength="100" placeholder="예: 영화 한 편 쏜다"></label>
        <button class="btn red">추가</button>
      </form>
    </div>

    <div class="card sketch">
      <h2>체험 계정 되돌리기</h2>
      <p class="sub">체험 계정(demo·demo_minsu·demo_jieun)이 보내거나 받은 영수증과 제안·이력·신고를 모두 지우고 처음 시나리오로 다시 채워요. 다른 회원이 체험 계정과 주고받은 영수증도 함께 지워져요. 계정과 비밀번호는 그대로예요. 제출·시연 직전에 한 번 눌러 주세요.</p>
      <form method="post" action="/admin/settings" class="row">
        <input type="hidden" name="csrf" value="${csrf}"><input type="hidden" name="op" value="demo">
        <label><span>확인을 위해 “되돌리기”라고 적어 주세요</span><input type="text" name="confirm" required autocomplete="off" placeholder="되돌리기"></label>
        <button class="btn red">체험 계정 되돌리기</button>
      </form>
    </div>
</c:if>
  </main>
</div>
</body>
</html>
