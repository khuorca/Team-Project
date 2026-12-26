<%@ page pageEncoding="UTF-8" %>
<%@ include file="WEB-INF/header.jspf" %>
<main id="view" class="login-page-main" data-page="login" tabindex="-1"
      data-local-mode="<%= Boolean.getBoolean("future.local") ? (Boolean.getBoolean("future.demo") ? "demo" : "normal") : "" %>">
    <p class="empty">불러오는 중…</p>
</main>
<%@ include file="WEB-INF/footer.jspf" %>
