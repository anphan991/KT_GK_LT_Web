<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title><c:out value="${pageTitle}"/></title>
</head>
<body>
    <section class="auth-card">
        <h1>Đăng nhập MyLedger</h1>
        <p class="auth-subtitle">Truy cập không gian quản lý tài chính cá nhân và danh mục thu chi.</p>

        <c:if test="${not empty errorMessage}">
            <div class="alert-banner alert-danger" role="alert">
                <c:out value="${errorMessage}"/>
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <div class="form-group-ui">
                <label class="form-label-ui" for="username">Tên đăng nhập hoặc email</label>
                <input class="form-input-ui" id="username" type="text" name="username"
                       value="<c:out value='${username}'/>" required autocomplete="username"
                       placeholder="Nhập username hoặc email...">
            </div>

            <div class="form-group-ui">
                <label class="form-label-ui" for="password">Mật khẩu</label>
                <input class="form-input-ui" id="password" type="password" name="password"
                       required autocomplete="current-password" placeholder="Nhập mật khẩu...">
            </div>

            <button class="btn-primary-ui" type="submit" style="width:100%;">Đăng nhập</button>
        </form>

        <div class="auth-demo-box">
            <div style="font-weight:700;margin-bottom:8px;color:#0f172a;">Đăng nhập nhanh, mật khẩu 123456</div>
            <div style="display:flex;gap:8px;flex-wrap:wrap;">
                <button type="button" class="btn-secondary-ui btn-sm-ui" onclick="fillDemoLogin('admin','123456')">Admin</button>
                <button type="button" class="btn-secondary-ui btn-sm-ui" onclick="fillDemoLogin('user01','123456')">user1</button>
                <button type="button" class="btn-secondary-ui btn-sm-ui" onclick="fillDemoLogin('user02','123456')">user2</button>
            </div>
        </div>

        <p style="margin:18px 0 0;font-size:14px;color:#64748b;text-align:center;">
            Chưa có tài khoản?
            <a style="color:#1d4ed8;font-weight:700;text-decoration:none;" href="${pageContext.request.contextPath}/register">
                Đăng ký tài khoản mới
            </a>
        </p>
    </section>

    <script>
        function fillDemoLogin(u, p) {
            var uEl = document.getElementById('username');
            var pEl = document.getElementById('password');
            if (uEl) { uEl.value = u; }
            if (pEl) { pEl.value = p; }
        }
    </script>
</body>
</html>
