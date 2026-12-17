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
            <div class="hero-eyebrow">Nhiệm vụ tài chính</div>
            <h1>Quản lý nhiệm vụ thu chi</h1>
            <p>Theo dõi kế hoạch thanh toán, đính kèm biên lai minh chứng và xuất báo cáo dữ liệu.</p>
        </div>
        <div class="hero-actions">
            <c:url var="exportUrl" value="/tasks/export">
                <c:if test="${not empty keyword}"><c:param name="q" value="${keyword}"/></c:if>
                <c:if test="${not empty selectedCategoryId}"><c:param name="categoryId" value="${selectedCategoryId}"/></c:if>
                <c:if test="${not empty selectedStatus}"><c:param name="status" value="${selectedStatus}"/></c:if>
                <c:if test="${not empty selectedFlowType}"><c:param name="flowType" value="${selectedFlowType}"/></c:if>
                <c:if test="${not empty selectedSort}"><c:param name="sort" value="${selectedSort}"/></c:if>
            </c:url>
            <a class="btn-secondary-ui btn-hero-glass" href="${exportUrl}">Xuất CSV</a>
            <a class="btn-primary-ui btn-hero-white" href="${pageContext.request.contextPath}/tasks/new">+ Thêm nhiệm vụ</a>
        </div>
    </section>

    <div class="mini-stats-bar">
        <div class="mini-stat-box">
            <span>Tổng thu theo bộ lọc</span>
            <strong style="color:#047857;"><c:out value="${formattedFilteredIncome}"/></strong>
        </div>
        <div class="mini-stat-box">
            <span>Tổng chi theo bộ lọc</span>
            <strong style="color:#b91c1c;"><c:out value="${formattedFilteredExpense}"/></strong>
        </div>
        <div class="mini-stat-box">
            <span>Khoản chưa hoàn thành</span>
            <strong style="color:#b45309;">${filteredPendingCount} nhiệm vụ</strong>
        </div>
    </div>

    <form class="filter-panel" method="get" action="${pageContext.request.contextPath}/tasks">
        <div class="filter-row">
            <div class="filter-group" style="flex:1;min-width:190px;">
                <label for="q">Từ khóa tìm kiếm</label>
                <input id="q" name="q" type="text" class="form-input-ui"
                       value="<c:out value='${keyword}'/>" placeholder="Tìm tiêu đề, mã, ghi chú...">
            </div>
            <div class="filter-group" style="min-width:170px;">
                <label for="categoryId">Danh mục</label>
                <select id="categoryId" name="categoryId" class="form-select-ui">
                    <option value="">Tất cả danh mục</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${cat.categoryId}" ${selectedCategoryId == cat.categoryId ? 'selected' : ''}>
                            <c:out value="${cat.categoryName}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="filter-group" style="min-width:130px;">
                <label for="flowType">Dòng tiền</label>
                <select id="flowType" name="flowType" class="form-select-ui">
                    <option value="">Tất cả</option>
                    <option value="INCOME" ${selectedFlowType == 'INCOME' ? 'selected' : ''}>Thu nhập</option>
                    <option value="EXPENSE" ${selectedFlowType == 'EXPENSE' ? 'selected' : ''}>Chi tiêu</option>
                </select>
            </div>
            <div class="filter-group" style="min-width:140px;">
                <label for="status">Trạng thái</label>
                <select id="status" name="status" class="form-select-ui">
                    <option value="">Tất cả</option>
                    <option value="COMPLETED" ${selectedStatus == 'COMPLETED' ? 'selected' : ''}>Đã hoàn thành</option>
                    <option value="PENDING" ${selectedStatus == 'PENDING' ? 'selected' : ''}>Chờ thực hiện</option>
                    <option value="OVERDUE" ${selectedStatus == 'OVERDUE' ? 'selected' : ''}>Quá hạn</option>
                </select>
            </div>
            <div class="filter-group" style="min-width:155px;">
                <label for="sort">Sắp xếp</label>
                <select id="sort" name="sort" class="form-select-ui">
                    <option value="due_desc" ${selectedSort == 'due_desc' ? 'selected' : ''}>Hạn mới nhất</option>
                    <option value="due_asc" ${selectedSort == 'due_asc' ? 'selected' : ''}>Hạn gần nhất</option>
                    <option value="amount_desc" ${selectedSort == 'amount_desc' ? 'selected' : ''}>Số tiền giảm dần</option>
                    <option value="amount_asc" ${selectedSort == 'amount_asc' ? 'selected' : ''}>Số tiền tăng dần</option>
                </select>
            </div>
            <button type="submit" class="btn-primary-ui">Tìm kiếm</button>
            <a class="btn-secondary-ui" href="${pageContext.request.contextPath}/tasks">Đặt lại</a>
        </div>
    </form>

    <section class="finance-panel">
        <div class="finance-panel-header">
            <div class="finance-panel-title">
                <h2>Danh sách nhiệm vụ (${totalTasks})</h2>
                <p>Hiển thị 6 nhiệm vụ mỗi trang, nhấn vào ảnh để phóng to chứng từ.</p>
            </div>
        </div>

        <div class="finance-table-wrap">
            <table class="finance-table">
                <thead>
                    <tr>
                        <th>Minh chứng</th>
                        <th>Mã</th>
                        <th>Tiêu đề nhiệm vụ</th>
                        <th>Danh mục</th>
                        <th>Hạn thực hiện</th>
                        <th>Số tiền</th>
                        <th>Trạng thái</th>
                        <th>Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty tasks}">
                            <tr>
                                <td colspan="8" style="text-align:center;color:#64748b;padding:34px;">
                                    Không tìm thấy nhiệm vụ tài chính nào phù hợp.
                                </td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="t" items="${tasks}">
                                <tr>
                                    <td>
                                        <div class="thumb-sm"
                                             data-src="${pageContext.request.contextPath}/${t.safeEvidencePath}"
                                             data-title="<c:out value='${t.title}'/>"
                                             onclick="openEvidenceLightbox(this.dataset.src, this.dataset.title)">
                                            <img src="${pageContext.request.contextPath}/${t.safeEvidencePath}" alt="Minh chứng">
                                        </div>
                                    </td>
                                    <td><code><c:out value="${t.taskCode}"/></code></td>
                                    <td>
                                        <a style="font-weight:700;text-decoration:none;color:#1d4ed8;"
                                           href="${pageContext.request.contextPath}/tasks/detail?id=${t.taskId}">
                                            <c:out value="${t.title}"/>
                                        </a>
                                        <div style="font-size:12px;color:#64748b;margin-top:2px;">
                                            Ưu tiên: <c:out value="${t.priorityLabel}"/>, ví <c:out value="${t.walletName}"/>
                                        </div>
                                    </td>
                                    <td><c:out value="${t.categoryName}"/></td>
                                    <td class="num-tabular"><c:out value="${t.dueDate}"/></td>
                                    <td class="num-tabular">
                                        <strong style="color:${t.income ? '#047857' : '#b91c1c'};">
                                            ${t.income ? '+' : '-'} <c:out value="${t.formattedAmount}"/>
                                        </strong>
                                    </td>
                                    <td>
                                        <span class="badge-ui ${t.status == 'COMPLETED' ? 'badge-done' : (t.status == 'OVERDUE' ? 'badge-overdue' : 'badge-pending')}">
                                            <c:out value="${t.statusLabel}"/>
                                        </span>
                                    </td>
                                    <td>
                                        <div class="table-actions">
                                            <form method="post" action="${pageContext.request.contextPath}/tasks/toggle-status" style="margin:0;">
                                                <input type="hidden" name="id" value="${t.taskId}">
                                                <button type="submit" class="btn-secondary-ui btn-sm-ui"
                                                        title="${t.completed ? 'Chuyển sang chờ xử lý' : 'Đánh dấu hoàn thành'}">
                                                    ${t.completed ? 'Mở lại' : 'Xong'}
                                                </button>
                                            </form>
                                            <a class="btn-secondary-ui btn-sm-ui"
                                               href="${pageContext.request.contextPath}/tasks/detail?id=${t.taskId}">Xem</a>
                                            <a class="btn-secondary-ui btn-sm-ui" style="background:#eff6ff;color:#1d4ed8;"
                                               href="${pageContext.request.contextPath}/tasks/edit?id=${t.taskId}">Sửa</a>
                                            <a class="btn-danger-ui btn-sm-ui"
                                               href="${pageContext.request.contextPath}/tasks/delete?id=${t.taskId}">Xóa</a>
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
        <nav class="pagination-bar" aria-label="Phân trang nhiệm vụ">
            <div class="pagination-meta">
                <span>Trang <strong>${currentPage}</strong> / <strong>${totalPages}</strong></span>
                <span class="badge-ui badge-neutral">Tổng ${totalTasks} nhiệm vụ</span>
            </div>
            <div class="pagination-links">
                <c:url var="prevUrl" value="/tasks">
                    <c:param name="page" value="${currentPage - 1}"/>
                    <c:if test="${not empty keyword}"><c:param name="q" value="${keyword}"/></c:if>
                    <c:if test="${not empty selectedCategoryId}"><c:param name="categoryId" value="${selectedCategoryId}"/></c:if>
                    <c:if test="${not empty selectedStatus}"><c:param name="status" value="${selectedStatus}"/></c:if>
                    <c:if test="${not empty selectedFlowType}"><c:param name="flowType" value="${selectedFlowType}"/></c:if>
                    <c:if test="${not empty selectedSort}"><c:param name="sort" value="${selectedSort}"/></c:if>
                </c:url>
                <a class="page-btn ${currentPage <= 1 ? 'disabled' : ''}" href="${prevUrl}" aria-label="Trang trước">‹</a>

                <c:forEach var="i" begin="1" end="${totalPages}">
                    <c:url var="pageUrl" value="/tasks">
                        <c:param name="page" value="${i}"/>
                        <c:if test="${not empty keyword}"><c:param name="q" value="${keyword}"/></c:if>
                        <c:if test="${not empty selectedCategoryId}"><c:param name="categoryId" value="${selectedCategoryId}"/></c:if>
                        <c:if test="${not empty selectedStatus}"><c:param name="status" value="${selectedStatus}"/></c:if>
                        <c:if test="${not empty selectedFlowType}"><c:param name="flowType" value="${selectedFlowType}"/></c:if>
                        <c:if test="${not empty selectedSort}"><c:param name="sort" value="${selectedSort}"/></c:if>
                    </c:url>
                    <a class="page-btn ${i == currentPage ? 'active' : ''}" href="${pageUrl}">${i}</a>
                </c:forEach>

                <c:url var="nextUrl" value="/tasks">
                    <c:param name="page" value="${currentPage + 1}"/>
                    <c:if test="${not empty keyword}"><c:param name="q" value="${keyword}"/></c:if>
                    <c:if test="${not empty selectedCategoryId}"><c:param name="categoryId" value="${selectedCategoryId}"/></c:if>
                    <c:if test="${not empty selectedStatus}"><c:param name="status" value="${selectedStatus}"/></c:if>
                    <c:if test="${not empty selectedFlowType}"><c:param name="flowType" value="${selectedFlowType}"/></c:if>
                    <c:if test="${not empty selectedSort}"><c:param name="sort" value="${selectedSort}"/></c:if>
                </c:url>
                <a class="page-btn ${currentPage >= totalPages ? 'disabled' : ''}" href="${nextUrl}" aria-label="Trang sau">›</a>
            </div>
        </nav>
    </c:if>
</body>
</html>
