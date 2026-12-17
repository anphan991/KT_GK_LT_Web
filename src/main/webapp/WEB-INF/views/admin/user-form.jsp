<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<section class="panel-card" style="max-width: 780px;">
    <div style="display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-bottom: 18px; flex-wrap: wrap;">
        <div>
            <h2 style="margin: 0; font-size: 19px; font-weight: 800;">
                ${editMode ? 'Cập nhật thông tin tài khoản' : 'Tạo tài khoản mới'}
            </h2>
            <p style="margin: 4px 0 0; color: #64748b; font-size: 13.5px;">
                Quản lý thông tin định danh, phân quyền và trạng thái đăng nhập của tài khoản.
            </p>
        </div>
        <a class="btn-secondary-ui btn-sm-ui" href="${pageContext.request.contextPath}/admin/users">Quay lại danh sách</a>
    </div>

    <c:if test="${not empty errorMessage}">
        <div class="alert-banner alert-error">
            <c:out value="${errorMessage}" />
        </div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/admin/users/save">
        <c:if test="${editMode}">
            <input type="hidden" name="userId" value="${userForm.userId}" />
        </c:if>

        <div class="form-grid">
            <div class="form-group-ui">
                <label class="form-label-ui" for="username">Tên đăng nhập</label>
                <input class="form-input-ui" id="username" name="username" type="text" required
                       value="<c:out value='${userForm.username}'/>"
                       ${editMode ? 'readonly style="background:#f8fafc;"' : ''}
                       placeholder="Từ 3 đến 50 ký tự" />
            </div>

            <div class="form-group-ui">
                <label class="form-label-ui" for="fullname">Họ và tên</label>
                <input class="form-input-ui" id="fullname" name="fullname" type="text" required
                       value="<c:out value='${userForm.fullname}'/>"
                       placeholder="Nhập họ tên đầy đủ" />
            </div>

            <div class="form-group-ui">
                <label class="form-label-ui" for="email">Email</label>
                <input class="form-input-ui" id="email" name="email" type="email" required
                       value="<c:out value='${userForm.email}'/>"
                       placeholder="example@domain.com" />
            </div>

            <div class="form-group-ui">
                <label class="form-label-ui" for="phone">Số điện thoại</label>
                <input class="form-input-ui" id="phone" name="phone" type="text"
                       value="<c:out value='${userForm.phone}'/>"
                       placeholder="Ví dụ: 0901234567" />
            </div>

            <div class="form-group-ui">
                <label class="form-label-ui" for="role">Vai trò hệ thống</label>
                <select class="form-select-ui" id="role" name="role">
                    <option value="USER" ${userForm.role ne 'ADMIN' ? 'selected' : ''}>Thành viên (USER)</option>
                    <option value="ADMIN" ${userForm.role eq 'ADMIN' ? 'selected' : ''}>Quản trị viên (ADMIN)</option>
                </select>
            </div>

            <div class="form-group-ui">
                <label class="form-label-ui" for="password">
                    ${editMode ? 'Mật khẩu mới (bỏ trống nếu giữ nguyên)' : 'Mật khẩu'}
                </label>
                <input class="form-input-ui" id="password" name="password" type="password"
                       ${editMode ? '' : 'required'}
                       placeholder="Tối thiểu 6 ký tự" />
            </div>

            <div class="form-group-ui full-span">
                <label style="display: inline-flex; align-items: center; gap: 10px; font-weight: 600; cursor: pointer;">
                    <input type="checkbox" name="active" value="true" ${userForm.active ? 'checked' : ''} />
                    <span>Tài khoản đang kích hoạt (cho phép đăng nhập)</span>
                </label>
            </div>
        </div>

        <div style="display: flex; justify-content: flex-end; gap: 10px; margin-top: 20px;">
            <a class="btn-secondary-ui" href="${pageContext.request.contextPath}/admin/users">Hủy bỏ</a>
            <button class="btn-primary-ui" type="submit">
                ${editMode ? 'Lưu thay đổi' : 'Tạo tài khoản'}
            </button>
        </div>
    </form>
</section>
