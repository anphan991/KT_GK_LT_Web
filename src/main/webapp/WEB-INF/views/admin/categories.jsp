<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<section class="admin-panel">
    <div class="admin-panel-header">
        <div class="admin-panel-title">
            <h2>${editMode ? 'Cập nhật danh mục mặc định' : 'Thêm danh mục mặc định hệ thống'}</h2>
            <p>Cấu hình bộ danh mục mẫu dùng chung cho toàn hệ thống, tách biệt hoàn toàn với danh mục riêng của từng thành viên.</p>
        </div>
        <c:if test="${editMode}">
            <a class="btn-secondary-ui btn-sm-ui" href="${pageContext.request.contextPath}/admin/categories">Hủy chỉnh sửa</a>
        </c:if>
    </div>

    <div style="padding: 20px 22px;">
        <form method="post" action="${pageContext.request.contextPath}/admin/categories/save">
            <c:if test="${editMode}">
                <input type="hidden" name="categoryId" value="${categoryForm.categoryId}" />
            </c:if>

            <div class="form-grid">
                <div class="form-group-ui">
                    <label class="form-label-ui" for="categoryName">Tên danh mục</label>
                    <input class="form-input-ui" id="categoryName" name="categoryName" type="text" required
                           value="<c:out value='${categoryForm.categoryName}'/>"
                           placeholder="Ví dụ: Chi phí học tập" />
                </div>

                <div class="form-group-ui">
                    <label class="form-label-ui" for="categoryCode">Mã danh mục</label>
                    <input class="form-input-ui" id="categoryCode" name="categoryCode" type="text"
                           value="<c:out value='${categoryForm.categoryCode}'/>"
                           placeholder="Để trống để tự động tạo mã" />
                </div>

                <div class="form-group-ui">
                    <label class="form-label-ui" for="flowType">Loại dòng tiền</label>
                    <select class="form-select-ui" id="flowType" name="flowType">
                        <option value="EXPENSE" ${categoryForm.flowType ne 'INCOME' ? 'selected' : ''}>Chi tiêu</option>
                        <option value="INCOME" ${categoryForm.flowType eq 'INCOME' ? 'selected' : ''}>Thu nhập</option>
                    </select>
                </div>

                <div class="form-group-ui">
                    <label class="form-label-ui" for="iconColor">Màu nhận diện</label>
                    <c:set var="colorVal" value="${not empty categoryForm.iconColor ? categoryForm.iconColor : '#1d4ed8'}" />
                    <input class="form-input-ui" id="iconColor" name="iconColor" type="color"
                           style="padding: 4px 8px; height: 42px;"
                           value="<c:out value='${colorVal}'/>" />
                </div>

                <div class="form-group-ui full-span">
                    <label class="form-label-ui" for="description">Mô tả ngắn</label>
                    <input class="form-input-ui" id="description" name="description" type="text"
                           value="<c:out value='${categoryForm.description}'/>"
                           placeholder="Mô tả mục đích sử dụng của danh mục mặc định" />
                </div>

                <div class="form-group-ui full-span">
                    <label style="display: inline-flex; align-items: center; gap: 10px; font-weight: 600; cursor: pointer;">
                        <input type="checkbox" name="active" value="true" ${categoryForm.active ? 'checked' : ''} />
                        <span>Kích hoạt hiển thị trong bộ danh mục mặc định</span>
                    </label>
                </div>
            </div>

            <div style="display: flex; justify-content: flex-end; gap: 10px; margin-top: 16px;">
                <button class="btn-primary-ui btn-sm-ui" type="submit">
                    ${editMode ? 'Cập nhật danh mục mẫu' : '+ Thêm danh mục mẫu'}
                </button>
            </div>
        </form>
    </div>
</section>

<section class="admin-panel">
    <div class="admin-panel-header">
        <div class="admin-panel-title">
            <h2>Danh mục mặc định hệ thống (${totalCategories})</h2>
            <p>Chỉ quản lý danh mục dùng chung, không hiển thị danh mục cá nhân hay số dư của thành viên.</p>
        </div>
        <div class="admin-toolbar">
            <form class="admin-search" method="get" action="${pageContext.request.contextPath}/admin/categories">
                <input type="text" name="q" value="<c:out value='${keyword}'/>" placeholder="Tìm tên hoặc mã danh mục..." />
                <select name="flowType">
                    <option value="">Tất cả dòng tiền</option>
                    <option value="EXPENSE" ${selectedFlowType eq 'EXPENSE' ? 'selected' : ''}>Chi tiêu</option>
                    <option value="INCOME" ${selectedFlowType eq 'INCOME' ? 'selected' : ''}>Thu nhập</option>
                </select>
                <button class="btn-secondary-ui btn-sm-ui" type="submit">Tìm kiếm</button>
                <a class="btn-secondary-ui btn-sm-ui" href="${pageContext.request.contextPath}/admin/categories">Đặt lại</a>
            </form>
        </div>
    </div>

    <div class="finance-table-wrap">
        <table class="finance-table">
            <thead>
                <tr>
                    <th class="col-nowrap">ID</th>
                    <th class="col-nowrap">Mã</th>
                    <th>Tên danh mục</th>
                    <th class="col-nowrap">Loại</th>
                    <th>Mô tả</th>
                    <th class="col-nowrap">Trạng thái</th>
                    <th class="col-nowrap">Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${empty categories}">
                        <tr>
                            <td colspan="7" style="text-align: center; color: #64748b; padding: 30px;">
                                Chưa có danh mục mặc định phù hợp với bộ lọc.
                            </td>
                        </tr>
                    </c:when>
                    <c:otherwise>
                        <c:forEach var="cat" items="${categories}">
                            <tr>
                                <td class="col-nowrap"><strong>#${cat.categoryId}</strong></td>
                                <td class="col-nowrap"><code><c:out value="${cat.categoryCode}" /></code></td>
                                <td>
                                    <span class="color-swatch-dot" style="background: <c:out value='${cat.iconColor}'/>;"></span>
                                    <strong><c:out value="${cat.categoryName}" /></strong>
                                </td>
                                <td class="col-nowrap">
                                    <span class="badge-ui ${cat.flowType eq 'INCOME' ? 'badge-income' : 'badge-expense'}">
                                        <c:out value="${cat.flowLabel}" />
                                    </span>
                                </td>
                                <td style="color: #64748b;">
                                    <c:out value="${not empty cat.description ? cat.description : 'Danh mục chuẩn hệ thống'}" />
                                </td>
                                <td class="col-nowrap">
                                    <span class="badge-ui ${cat.active ? 'badge-done' : 'badge-neutral'}">
                                        ${cat.active ? 'Đang bật' : 'Tạm tắt'}
                                    </span>
                                </td>
                                <td class="col-nowrap">
                                    <div class="table-actions">
                                        <a class="btn-secondary-ui btn-sm-ui"
                                           href="${pageContext.request.contextPath}/admin/categories?editId=${cat.categoryId}">Sửa</a>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/categories/toggle-active" style="margin: 0;">
                                            <input type="hidden" name="id" value="${cat.categoryId}" />
                                            <button type="submit" class="btn-secondary-ui btn-sm-ui">
                                                ${cat.active ? 'Tạm tắt' : 'Kích hoạt'}
                                            </button>
                                        </form>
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
            <span class="badge-ui badge-neutral">Tổng ${totalCategories} danh mục mặc định</span>
        </div>
        <div class="pagination-links">
            <c:url var="prevUrl" value="/admin/categories">
                <c:param name="q" value="${keyword}" />
                <c:param name="flowType" value="${selectedFlowType}" />
                <c:param name="page" value="${currentPage > 1 ? currentPage - 1 : 1}" />
            </c:url>
            <a class="page-btn ${currentPage <= 1 ? 'disabled' : ''}" href="${prevUrl}">Trước</a>
            <c:forEach var="p" begin="1" end="${totalPages}">
                <c:url var="pUrl" value="/admin/categories">
                    <c:param name="q" value="${keyword}" />
                    <c:param name="flowType" value="${selectedFlowType}" />
                    <c:param name="page" value="${p}" />
                </c:url>
                <a class="page-btn ${p == currentPage ? 'active' : ''}" href="${pUrl}">${p}</a>
            </c:forEach>
            <c:url var="nextUrl" value="/admin/categories">
                <c:param name="q" value="${keyword}" />
                <c:param name="flowType" value="${selectedFlowType}" />
                <c:param name="page" value="${currentPage < totalPages ? currentPage + 1 : totalPages}" />
            </c:url>
            <a class="page-btn ${currentPage >= totalPages ? 'disabled' : ''}" href="${nextUrl}">Sau</a>
        </div>
    </div>
</section>
