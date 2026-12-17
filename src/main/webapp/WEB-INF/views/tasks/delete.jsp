<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title><c:out value="${pageTitle}"/></title>
</head>
<body>
    <section class="auth-card" style="max-width:560px;">
        <h1 style="color:#b91c1c;">Xác nhận xóa nhiệm vụ</h1>
        <p class="auth-subtitle">Dữ liệu nhiệm vụ này sẽ bị xóa vĩnh viễn khỏi hệ thống.</p>

        <div style="display:flex;gap:16px;align-items:center;padding:16px;border:1px solid #e2e8f0;border-radius:12px;background:#f8fafc;margin-bottom:20px;">
            <img src="${pageContext.request.contextPath}/${task.safeEvidencePath}" alt="Minh chứng"
                 style="width:104px;height:70px;object-fit:cover;border-radius:8px;border:1px solid #cbd5e1;">
            <div>
                <h2 style="margin:0 0 6px;font-size:17px;"><c:out value="${task.title}"/></h2>
                <div style="font-size:13.5px;color:#475569;">
                    Mã nhiệm vụ: <code><c:out value="${task.taskCode}"/></code>,
                    số tiền: <strong class="num-tabular"><c:out value="${task.formattedAmount}"/></strong><br>
                    Danh mục: <strong><c:out value="${task.categoryName}"/></strong>
                </div>
            </div>
        </div>

        <form method="post" action="${pageContext.request.contextPath}/tasks/delete">
            <input type="hidden" name="id" value="${task.taskId}">
            <div style="display:flex;gap:12px;justify-content:flex-end;">
                <a class="btn-secondary-ui" href="${pageContext.request.contextPath}/tasks">Hủy bỏ</a>
                <button class="btn-danger-ui" type="submit">Xác nhận xóa</button>
            </div>
        </form>
    </section>
</body>
</html>
