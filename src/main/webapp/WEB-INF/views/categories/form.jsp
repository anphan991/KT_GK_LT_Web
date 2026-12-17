<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title><c:out value="${pageTitle}"/></title>
</head>
<body>
    <section class="auth-card" style="max-width:640px;">
        <div style="display:flex;justify-content:space-between;align-items:center;gap:12px;margin-bottom:18px;flex-wrap:wrap;">
            <div>
                <h1 style="margin:0 0 4px;"><c:out value="${editMode ? 'Cập nhật danh mục tài chính' : 'Thêm danh mục tài chính'}"/></h1>
                <p class="auth-subtitle" style="margin:0;">Thiết lập loại dòng tiền, màu nhận diện và định mức tháng cho danh mục.</p>
            </div>
            <a class="btn-secondary-ui" href="${pageContext.request.contextPath}/categories">Quay lại danh sách</a>
        </div>

        <c:if test="${not empty errorMessage}">
            <div class="alert-banner alert-danger" role="alert"><c:out value="${errorMessage}"/></div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/categories/save">
            <c:if test="${editMode}">
                <input type="hidden" name="categoryId" value="${categoryForm.categoryId}">
            </c:if>

            <div class="form-grid">
                <div class="form-group-ui">
                    <label class="form-label-ui" for="categoryName">Tên danh mục</label>
                    <input class="form-input-ui" id="categoryName" name="categoryName" type="text" maxlength="120" required
                           value="<c:out value='${categoryForm.categoryName}'/>" placeholder="Ví dụ: Đầu tư tích lũy">
                </div>
                <div class="form-group-ui">
                    <label class="form-label-ui" for="categoryCode">Mã danh mục (để trống tự tạo)</label>
                    <input class="form-input-ui" id="categoryCode" name="categoryCode" type="text" maxlength="60"
                           value="<c:out value='${categoryForm.categoryCode}'/>" placeholder="EXP-INVEST">
                </div>
            </div>

            <div class="form-grid">
                <div class="form-group-ui">
                    <label class="form-label-ui" for="flowType">Loại dòng tiền</label>
                    <select class="form-select-ui" id="flowType" name="flowType">
                        <option value="EXPENSE" ${categoryForm.flowType == 'EXPENSE' ? 'selected' : ''}>Chi tiêu</option>
                        <option value="INCOME" ${categoryForm.flowType == 'INCOME' ? 'selected' : ''}>Thu nhập</option>
                    </select>
                </div>
                <div class="form-group-ui">
                    <label class="form-label-ui" for="monthlyQuota">Định mức tháng (VNĐ)</label>
                    <input class="form-input-ui" id="monthlyQuota" name="monthlyQuota" type="number" min="0" step="50000"
                           value="<c:out value='${categoryForm.monthlyQuota != null ? categoryForm.monthlyQuota.longValue() : 0}'/>">
                </div>
            </div>

            <div class="form-group-ui">
                <label class="form-label-ui" for="iconColor">Màu nhận diện trên biểu đồ</label>
                <div class="color-picker-row">
                    <input id="iconColor" name="iconColor" type="color"
                           value="<c:out value='${not empty categoryForm.iconColor ? categoryForm.iconColor : "#2563eb"}'/>"
                           style="width:48px;height:38px;border:1px solid #cbd5e1;border-radius:8px;padding:2px;background:#fff;cursor:pointer;">
                    <button type="button" class="btn-secondary-ui btn-sm-ui" onclick="pickCategoryColor('#1d4ed8')">Xanh dương</button>
                    <button type="button" class="btn-secondary-ui btn-sm-ui" onclick="pickCategoryColor('#047857')">Xanh ngọc</button>
                    <button type="button" class="btn-secondary-ui btn-sm-ui" onclick="pickCategoryColor('#b45309')">Hổ phách</button>
                    <button type="button" class="btn-secondary-ui btn-sm-ui" onclick="pickCategoryColor('#be123c')">Đỏ ruby</button>
                    <button type="button" class="btn-secondary-ui btn-sm-ui" onclick="pickCategoryColor('#7c3aed')">Tím</button>
                </div>
            </div>

            <div class="form-group-ui">
                <label class="form-label-ui" for="description">Mô tả danh mục</label>
                <textarea class="form-input-ui" id="description" name="description" rows="3" maxlength="300"
                          style="height:auto;padding-top:10px;padding-bottom:10px;"
                          placeholder="Ghi chú phạm vi sử dụng danh mục..."><c:out value="${categoryForm.description}"/></textarea>
            </div>

            <label class="checkbox-row">
                <input type="checkbox" name="active" value="true" ${categoryForm.active ? 'checked' : ''}>
                <span>Kích hoạt sử dụng danh mục</span>
            </label>

            <div style="display:flex;gap:12px;justify-content:flex-end;">
                <a class="btn-secondary-ui" href="${pageContext.request.contextPath}/categories">Hủy bỏ</a>
                <button class="btn-primary-ui" type="submit">
                    <c:out value="${editMode ? 'Lưu thay đổi' : 'Thêm danh mục'}"/>
                </button>
            </div>
        </form>
    </section>

    <script>
        function pickCategoryColor(hex) {
            var input = document.getElementById('iconColor');
            if (input) { input.value = hex; }
        }
    </script>
</body>
</html>
