<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Từ chối truy cập | MyLedger</title>
</head>
<body>
    <section class="auth-card" style="text-align:center;">
        <h1 style="color:#b91c1c;">Không có quyền truy cập</h1>
        <p class="auth-subtitle">Bạn không có quyền truy cập vào tài nguyên này.</p>
        <div style="display:flex;gap:12px;justify-content:center;flex-wrap:wrap;margin-top:18px;">
            <a class="btn-primary-ui" href="${pageContext.request.contextPath}/home">Về trang chủ</a>
        </div>
    </section>
</body>
</html>
