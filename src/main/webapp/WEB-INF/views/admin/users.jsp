<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<div class="mini-stats-bar" style="grid-template-columns: repeat(4, minmax(0, 1fr));">
    <div class="mini-stat-box">
        <span>Tổng tài khoản</span>
        <strong>${systemUserCount}</strong>
    </div>
    <div class="mini-stat-box">
        <span>Đang hoạt động</span>
        <strong style="color: #047857;">${activeUserCount}</strong>
    </div>
    <div class="mini-stat-box">
        <span>Đang tạm khóa</span>
        <strong style="color: #b91c1c;">${lockedUserCount}</strong>
    </div>
    <div class="mini-stat-box">
        <span>Quản trị viên</span>
        <strong style="color: #1d4ed8;">${adminUserCount}</strong>
    </div>
</div>

<section class="admin-panel">
    <div class="admin-panel-header">
        <div class="admin-panel-title">
            <h2>Danh sách tài khoản (${totalUsers})</h2>
            <p>Tìm kiếm, lọc vai trò, phân trang, cập nhật quyền hoặc khóa mở tài khoản thành viên.</p>
        </div>
        <div class="admin-toolbar">
            <form class="admin-search" method="get" action="${pageContext.request.contextPath}/admin/users">
                <input type="text" name="q" value="<c:out value='${keyword}'/>" placeholder="Tìm tài khoản, họ tên, email..." />
                <select name="role">
                    <option value="">Tất cả vai trò</option>
                    <option value="USER" ${selectedRole eq 'USER' ? 'selected' : ''}>Thành viên</option>
                    <option value="ADMIN" ${selectedRole eq 'ADMIN' ? 'selected' : ''}>Quản trị viên</option>
                </select>
                <button class="btn-secondary-ui btn-sm-ui" type="submit">Tìm kiếm</button>
                <a class="btn-secondary-ui btn-sm-ui" href="${pageContext.request.contextPath}/admin/users">Đặt lại</a>
            </form>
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
                            <td colspan="8" style="text-align: center; color: #64748b; padding: 32px;">
                                Không tìm thấy tài khoản phù hợp với điều kiện lọc.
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
                                        <c:if test="${u.userId ne sessionScope.currentUser.userId}">
                                            <form method="post" action="${pageContext.request.contextPath}/admin/users/toggle-active" style="margin: 0;">
                                                <input type="hidden" name="id" value="${u.userId}" />
                                                <button type="submit" class="btn-secondary-ui btn-sm-ui">
                                                    ${u.active ? 'Khóa' : 'Mở khóa'}
                                                </button>
                                            </form>
                                            <a class="btn-danger-ui btn-sm-ui" href="${pageContext.request.contextPath}/admin/users/delete?id=${u.userId}">Xóa</a>
                                        </c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>

    <div class="pagination-bar" style="padding: 14px 18px;">
        <div class="pagination-meta">
            <span>Trang ${currentPage} / ${totalPages}</span>
            <span class="badge-ui badge-neutral">Tổng ${totalUsers} tài khoản</span>
        </div>
        <div class="pagination-links">
            <c:url var="prevUrl" value="/admin/users">
                <c:param name="q" value="${keyword}" />
                <c:param name="role" value="${selectedRole}" />
                <c:param name="page" value="${currentPage > 1 ? currentPage - 1 : 1}" />
            </c:url>
            <a class="page-btn ${currentPage <= 1 ? 'disabled' : ''}" href="${prevUrl}">Trước</a>
            <c:forEach var="p" begin="1" end="${totalPages}">
                <c:url var="pUrl" value="/admin/users">
                    <c:param name="q" value="${keyword}" />
                    <c:param name="role" value="${selectedRole}" />
                    <c:param name="page" value="${p}" />
                </c:url>
                <a class="page-btn ${p == currentPage ? 'active' : ''}" href="${pUrl}">${p}</a>
            </c:forEach>
            <c:url var="nextUrl" value="/admin/users">
                <c:param name="q" value="${keyword}" />
                <c:param name="role" value="${selectedRole}" />
                <c:param name="page" value="${currentPage < totalPages ? currentPage + 1 : totalPages}" />
            </c:url>
            <a class="page-btn ${currentPage >= totalPages ? 'disabled' : ''}" href="${nextUrl}">Sau</a>
        </div>
    </div>
</section>
