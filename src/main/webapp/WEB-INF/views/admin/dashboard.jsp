<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<section class="admin-stats">
    <div class="admin-stat">
        <div class="admin-stat-label">Tổng số tài khoản</div>
        <div class="admin-stat-value">${totalUsers}</div>
    </div>
    <div class="admin-stat">
        <div class="admin-stat-label">Đang hoạt động</div>
        <div class="admin-stat-value" style="color: #047857;">${activeUsers}</div>
    </div>
    <div class="admin-stat">
        <div class="admin-stat-label">Tài khoản bị khóa</div>
        <div class="admin-stat-value" style="color: #b91c1c;">${lockedUsers}</div>
    </div>
    <div class="admin-stat">
        <div class="admin-stat-label">Danh mục mặc định đang bật</div>
        <div class="admin-stat-value" style="color: #1d4ed8;">${activeSystemCategories} / ${systemCategories}</div>
    </div>
</section>

<div class="alert-banner alert-info" style="margin-bottom: 20px;">
    Phạm vi quản trị: Quản trị viên chỉ quản lý thông tin tài khoản, phân quyền (${adminUsers} quản trị viên) và danh mục mặc định dùng chung của hệ thống, không can thiệp vào ví tiền hay giao dịch cá nhân của người dùng.
</div>

<section class="admin-panel">
    <div class="admin-panel-header">
        <div class="admin-panel-title">
            <h2>Tài khoản người dùng trong hệ thống</h2>
            <p>Theo dõi trạng thái hoạt động, phân quyền và quản lý truy cập tài khoản.</p>
        </div>
        <div class="admin-toolbar">
            <a class="btn-secondary-ui btn-sm-ui" href="${pageContext.request.contextPath}/admin/categories">Danh mục mặc định</a>
            <a class="btn-secondary-ui btn-sm-ui" href="${pageContext.request.contextPath}/admin/users">Xem tất cả tài khoản</a>
            <a class="btn-primary-ui btn-sm-ui" href="${pageContext.request.contextPath}/admin/users/new">+ Thêm tài khoản</a>
        </div>
    </div>

    <div class="finance-table-wrap">
        <table class="finance-table">
            <thead>
                <tr>
                    <th class="col-nowrap">ID</th>
                    <th class="col-nowrap">Tài khoản</th>
                    <th>Họ và tên</th>
                    <th>Email</th>
                    <th class="col-nowrap">Số điện thoại</th>
                    <th class="col-nowrap">Vai trò</th>
                    <th class="col-nowrap">Trạng thái</th>
                    <th class="col-nowrap">Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty users}">
                        <tr>
                            <td colspan="8" style="text-align: center; color: #64748b; padding: 28px;">
                                Chưa có tài khoản nào trong hệ thống.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="u" items="${users}">
                            <tr>
                                <td class="col-nowrap"><strong>#${u.userId}</strong></td>
                                <td class="col-nowrap"><code><c:out value="${u.username}" /></code></td>
                                <td><strong><c:out value="${u.displayName}" /></strong></td>
                                <td><c:out value="${u.email}" /></td>
                                <td class="col-nowrap"><c:out value="${not empty u.phone ? u.phone : 'Chưa cập nhật'}" /></td>
                                <td class="col-nowrap">
                                    <span class="badge-ui ${u.admin ? 'badge-brand' : 'badge-neutral'}">
                                        <c:out value="${u.roleLabel}" />
                                    </span>
                                </td>
                                <td class="col-nowrap">
                                    <span class="badge-ui ${u.active ? 'badge-done' : 'badge-overdue'}">
                                        ${u.active ? 'Hoạt động' : 'Đã khóa'}
                                    </span>
                                </td>
                                <td class="col-nowrap">
                                    <div class="table-actions">
                                        <a class="btn-secondary-ui btn-sm-ui" href="${pageContext.request.contextPath}/admin/users/edit?id=${u.userId}">Sửa</a>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>
</section>
