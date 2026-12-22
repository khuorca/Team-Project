<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%
    response.setHeader("Cache-Control","no-store");
    if(session.getAttribute("csrf")==null)
        session.setAttribute("csrf",java.util.UUID.randomUUID().toString());
%>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width,initial-scale=1">
    <meta name="csrf" content="${sessionScope.csrf}">
    <title>100년의 예측</title>
    <link rel="stylesheet" href="css/style.css">
    <link rel="stylesheet" href="css/pages.css">
    <link rel="stylesheet" href="css/site.css">
    <script type="module" src="js/app.js"></script>
</head>
<body>
<div class="container">
    <header>
        <div class="header-inner">
            <div class="wrapper"><a href="#home" class="logo"><span class="logo-icon"></span><span class="logo-text">100년의 예측</span></a></div>
            <nav class="nav"><a href="#home">홈</a><a href="#explore">예측 탐험</a><a href="#debates">전체 토론</a></nav>
            <div class="wrapper" id="account"></div>
        </div>
    </header>
    <main class="page-main" id="view" tabindex="-1">데이터를 불러오고 있습니다…</main>
    <footer><a href="#home" class="footer-logo"><span class="logo-icon"></span>100년의 예측</a><small>《앞으로 100년》 독서 토론 · 응용프로그래밍개발 3조</small></footer>
</div>
<div id="notice" role="status" hidden></div>
</body>
</html>
