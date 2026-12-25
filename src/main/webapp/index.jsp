<%@ page pageEncoding="UTF-8" %>
<%@ include file="WEB-INF/header.jspf" %>
<main id="view" class="home" data-page="home" tabindex="-1">
    <section class="main-slide">
        <div><h1>100년 후,<br>우리가 마주할 미래는?</h1>
        <p>《앞으로 100년》의 예측을 읽고<br>지금의 현실과 비교하며 함께 토론해 보세요.</p>
        <a href="explore.jsp" class="h-pre">예측 탐험하기 <span>→</span></a></div>
        <img src="images/atlas.png" alt="펼친 책 위에 떠 있는 지구">
    </section>
    <section class="featured">
        <div class="toolbar"><h2>인기 예측</h2><a class="more" href="explore.jsp">더보기 ›</a></div>
        <div id="featuredPredictions" class="cards"></div>
    </section>
    <section class="featured">
        <div class="toolbar"><h2>인기 토론</h2><a class="more" href="debates.jsp">더보기 ›</a></div>
        <div id="featuredDebates" class="compact"></div>
    </section>
    <%@ include file="WEB-INF/invitation.jspf" %>
</main>
<%@ include file="WEB-INF/footer.jspf" %>
