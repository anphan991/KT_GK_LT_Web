<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title><c:out value="${pageTitle}"/></title>
</head>
<body>
    <section class="auth-card" style="max-width:560px;">
        <h1 style="color:#b91c1c;">Xác nhận xóa danh mục</h1>
        <p class="auth-subtitle">Kiểm tra thông tin danh mục trước khi xóa khỏi hệ thống.</p>

        <c:if test="${categoryItem.taskCount > 0}">
            <div class="alert-banner alert-danger" role="alert">
                Danh mục này đang có <strong>${categoryItem.taskCount}</strong> nhiệm vụ liên kết nên không thể xóa trước khi chuyển sang danh mục khác.
            </div>
        </c:if>

        <div style="padding:16px;border:1px solid #e2e8f0;border-radius:12px;background:#f8fafc;margin-bottom:20px;">
            <h2 style="margin:0 0 6px;font-size:18px;"><c:out value="${categoryItem.categoryName}"/></h2>
            <div style="font-size:13.5px;color:#475569;display:flex;gap:10px;flex-wrap:wrap;align-items:center;">
                <span>Mã: <code><c:out value="${categoryItem.categoryCode}"/></code></span>
                <span>Loại: <strong><c:out value="${categoryItem.flowLabel}"/></strong></span>
                <span>Nhiệm vụ liên kết: <strong>${categoryItem.taskCount}</strong></span>
            </div>
        </div>

        <form method="post" action="${pageContext.request.contextPath}/categories/delete">
            <input type="hidden" name="id" value="${categoryItem.categoryId}">
            <div style="display:flex;gap:12px;justify-content:flex-end;">
                <a class="btn-secondary-ui" href="${pageContext.request.contextPath}/categories">Quay lại</a>
                <button class="btn-danger-ui" type="submit">Xác nhận xóa</button>
            </div>
        </form>
    </section>
</body>
</html>
