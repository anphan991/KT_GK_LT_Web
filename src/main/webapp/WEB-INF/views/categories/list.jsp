<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title><c:out value="${pageTitle}"/></title>
</head>
<body>
    <section class="hero-banner">
        <div>
            <div class="hero-eyebrow">Danh mục ngân sách</div>
            <h1>Quản lý danh mục tài chính</h1>
            <p>Phân nhóm thu nhập, chi tiêu, theo dõi định mức tháng và tìm kiếm phân trang.</p>
        </div>
        <div class="hero-actions">
            <a class="btn-primary-ui btn-hero-white" href="${pageContext.request.contextPath}/categories/new">+ Thêm danh mục</a>
        </div>
    </section>

    <form class="filter-panel" method="get" action="${pageContext.request.contextPath}/categories">
        <div class="filter-row">
            <div class="filter-group" style="flex:1;min-width:210px;">
                <label for="q">Từ khóa tìm kiếm</label>
                <input id="q" name="q" type="text" class="form-input-ui"
                       value="<c:out value='${keyword}'/>" placeholder="Tìm tên hoặc mã danh mục...">
            </div>
            <div class="filter-group" style="min-width:150px;">
                <label for="flowType">Loại dòng tiền</label>
                <select id="flowType" name="flowType" class="form-select-ui">
                    <option value="">Tất cả dòng tiền</option>
                    <option value="INCOME" ${selectedFlowType == 'INCOME' ? 'selected' : ''}>Thu nhập</option>
                    <option value="EXPENSE" ${selectedFlowType == 'EXPENSE' ? 'selected' : ''}>Chi tiêu</option>
                </select>
            </div>
            <div class="filter-group" style="min-width:150px;">
                <label for="activeFilter">Trạng thái</label>
                <select id="activeFilter" name="activeFilter" class="form-select-ui">
                    <option value="">Tất cả</option>
                    <option value="active" ${selectedActiveFilter == 'active' ? 'selected' : ''}>Đang hoạt động</option>
                    <option value="inactive" ${selectedActiveFilter == 'inactive' ? 'selected' : ''}>Tạm ẩn</option>
                </select>
            </div>
            <button type="submit" class="btn-primary-ui">Tìm kiếm</button>
            <a class="btn-secondary-ui" href="${pageContext.request.contextPath}/categories">Đặt lại</a>
        </div>
    </form>

    <section class="finance-panel">
        <div class="finance-panel-header">
            <div class="finance-panel-title">
                <h2>Danh sách danh mục (${totalCategories})</h2>
                <p>Hiển thị 6 danh mục mỗi trang kèm tiến độ sử dụng định mức.</p>
            </div>
        </div>

        <div class="finance-table-wrap">
            <table class="finance-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Mã</th>
                        <th>Tên danh mục</th>
                        <th>Dòng tiền</th>
                        <th>Định mức và thực tế</th>
                        <th>Nhiệm vụ</th>
                        <th>Trạng thái</th>
                        <th>Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty categories}">
                            <tr>
                                <td colspan="8" style="text-align:center;color:#64748b;padding:34px;">
                                    Không tìm thấy danh mục nào phù hợp.
                                </td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="cat" items="${categories}">
                                <tr>
                                    <td><strong>#${cat.categoryId}</strong></td>
                                    <td><code><c:out value="${cat.categoryCode}"/></code></td>
                                    <td>
                                        <a style="font-weight:700;text-decoration:none;color:#1d4ed8;display:inline-flex;align-items:center;gap:8px;"
                                           href="${pageContext.request.contextPath}/categories/detail?id=${cat.categoryId}">
                                            <span class="color-swatch-dot" style="background:<c:out value='${cat.iconColor}'/>;"></span>
                                            <c:out value="${cat.categoryName}"/>
                                        </a>
                                    </td>
                                    <td>
                                        <span class="badge-ui ${cat.flowType == 'INCOME' ? 'badge-income' : 'badge-expense'}">
                                            <c:out value="${cat.flowLabel}"/>
                                        </span>
                                    </td>
                                    <td style="min-width:190px;">
                                        <div class="num-tabular" style="font-size:13px;">
                                            <strong><c:out value="${cat.formattedUsedAmount}"/></strong>
                                            <span style="color:#64748b;">/ <c:out value="${cat.formattedQuota}"/></span>
                                        </div>
                                        <c:set var="pct" value="${cat.usagePercent > 100 ? 100 : cat.usagePercent}"/>
                                        <div class="progress-track" style="height:6px;margin-top:5px;">
                                            <div class="progress-fill ${cat.overQuota ? 'danger' : (cat.usagePercent >= 80 ? 'warn' : '')}"
                                                 style="width:${pct}%;"></div>
                                        </div>
                                    </td>
                                    <td><span class="badge-ui badge-neutral">${cat.taskCount} nhiệm vụ</span></td>
                                    <td>
                                        <span class="badge-ui ${cat.active ? 'badge-done' : 'badge-neutral'}">
                                            ${cat.active ? 'Đang dùng' : 'Tạm ẩn'}
                                        </span>
                                    </td>
                                    <td>
                                        <div class="table-actions">
                                            <a class="btn-secondary-ui btn-sm-ui"
                                               href="${pageContext.request.contextPath}/categories/detail?id=${cat.categoryId}">Xem</a>
                                            <a class="btn-secondary-ui btn-sm-ui" style="background:#eff6ff;color:#1d4ed8;"
                                               href="${pageContext.request.contextPath}/categories/edit?id=${cat.categoryId}">Sửa</a>
                                            <a class="btn-danger-ui btn-sm-ui"
                                               href="${pageContext.request.contextPath}/categories/delete?id=${cat.categoryId}">Xóa</a>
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

    <c:if test="${totalPages > 1}">
        <nav class="pagination-bar" aria-label="Phân trang danh mục">
            <div class="pagination-meta">
                <span>Trang <strong>${currentPage}</strong> / <strong>${totalPages}</strong></span>
                <span class="badge-ui badge-neutral">Tổng ${totalCategories} danh mục</span>
            </div>
            <div class="pagination-links">
                <c:url var="prevUrl" value="/categories">
                    <c:param name="page" value="${currentPage - 1}"/>
                    <c:if test="${not empty keyword}"><c:param name="q" value="${keyword}"/></c:if>
                    <c:if test="${not empty selectedFlowType}"><c:param name="flowType" value="${selectedFlowType}"/></c:if>
                    <c:if test="${not empty selectedActiveFilter}"><c:param name="activeFilter" value="${selectedActiveFilter}"/></c:if>
                </c:url>
                <a class="page-btn ${currentPage <= 1 ? 'disabled' : ''}" href="${prevUrl}" aria-label="Trang trước">‹</a>

                <c:forEach var="i" begin="1" end="${totalPages}">
                    <c:url var="pageUrl" value="/categories">
                        <c:param name="page" value="${i}"/>
                        <c:if test="${not empty keyword}"><c:param name="q" value="${keyword}"/></c:if>
                        <c:if test="${not empty selectedFlowType}"><c:param name="flowType" value="${selectedFlowType}"/></c:if>
                        <c:if test="${not empty selectedActiveFilter}"><c:param name="activeFilter" value="${selectedActiveFilter}"/></c:if>
                    </c:url>
                    <a class="page-btn ${i == currentPage ? 'active' : ''}" href="${pageUrl}">${i}</a>
                </c:forEach>

                <c:url var="nextUrl" value="/categories">
                    <c:param name="page" value="${currentPage + 1}"/>
                    <c:if test="${not empty keyword}"><c:param name="q" value="${keyword}"/></c:if>
                    <c:if test="${not empty selectedFlowType}"><c:param name="flowType" value="${selectedFlowType}"/></c:if>
                    <c:if test="${not empty selectedActiveFilter}"><c:param name="activeFilter" value="${selectedActiveFilter}"/></c:if>
                </c:url>
                <a class="page-btn ${currentPage >= totalPages ? 'disabled' : ''}" href="${nextUrl}" aria-label="Trang sau">›</a>
            </div>
        </nav>
    </c:if>
</body>
</html>
