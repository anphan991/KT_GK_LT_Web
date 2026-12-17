<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title><c:out value="${pageTitle}"/></title>
</head>
<body>
    <section class="auth-card" style="max-width:540px;margin:0;">
        <h1 style="color:#b91c1c;">Xác nhận xóa tài khoản</h1>
        <p class="auth-subtitle">Toàn bộ ví tiền và nhiệm vụ của tài khoản này cũng sẽ bị xóa theo.</p>

        <div style="padding:16px;border:1px solid #e2e8f0;border-radius:12px;background:#f8fafc;margin-bottom:20px;">
            <div style="font-size:16px;font-weight:700;"><c:out value="${targetUser.displayName}"/></div>
            <div style="font-size:13.5px;color:#475569;margin-top:4px;">
                Tài khoản: <code><c:out value="${targetUser.username}"/></code>,
                Email: <strong><c:out value="${targetUser.email}"/></strong>,
                Vai trò: <strong><c:out value="${targetUser.role}"/></strong>
            </div>
        </div>

        <form method="post" action="${pageContext.request.contextPath}/admin/users/delete">
            <input type="hidden" name="id" value="${targetUser.userId}">
            <div style="display:flex;gap:12px;justify-content:flex-end;">
                <a class="btn-secondary-ui" href="${pageContext.request.contextPath}/admin/users">Quay lại</a>
                <button class="btn-danger-ui" type="submit">Xác nhận xóa</button>
            </div>
        </form>
    </section>
</body>
</html>
