<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title><c:out value="${pageTitle}"/></title>
</head>
<body>
    <section class="auth-card" style="max-width:580px;">
        <h1>Đăng ký tài khoản MyLedger</h1>
        <p class="auth-subtitle">Tạo tài khoản cá nhân để quản lý ví tiền, danh mục và kế hoạch chi tiêu.</p>

        <c:if test="${not empty errorMessage}">
            <div class="alert-banner alert-danger" role="alert">
                <c:out value="${errorMessage}"/>
            </div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/register">
            <div class="form-grid">
                <div class="form-group-ui">
                    <label class="form-label-ui" for="username">Tên đăng nhập</label>
                    <input class="form-input-ui" id="username" type="text" name="username"
                           value="<c:out value='${username}'/>" required maxlength="50"
                           placeholder="Ví dụ: sv24162004">
                </div>

                <div class="form-group-ui">
                    <label class="form-label-ui" for="fullname">Họ và tên</label>
                    <input class="form-input-ui" id="fullname" type="text" name="fullname"
                           value="<c:out value='${fullname}'/>" required maxlength="100"
                           placeholder="Nhập họ và tên...">
                </div>
            </div>

            <div class="form-grid">
                <div class="form-group-ui">
                    <label class="form-label-ui" for="email">Email</label>
                    <input class="form-input-ui" id="email" type="email" name="email"
                           value="<c:out value='${email}'/>" required maxlength="120"
                           placeholder="tenban@gmail.com">
                </div>

                <div class="form-group-ui">
                    <label class="form-label-ui" for="phone">Số điện thoại</label>
                    <input class="form-input-ui" id="phone" type="text" name="phone"
                           value="<c:out value='${phone}'/>" maxlength="20"
                           placeholder="0901234567">
                </div>
            </div>

            <div class="form-group-ui">
                <label class="form-label-ui" for="monthlyBudgetLimit">
                    Hạn mức chi dự kiến mỗi tháng (không bắt buộc)
                </label>
                <input class="form-input-ui" id="monthlyBudgetLimit" type="text" inputmode="numeric" name="monthlyBudgetLimit"
                       value="<c:out value='${monthlyBudgetLimit}'/>"
                       placeholder="Bỏ trống mặc định 15.000.000 đ, có thể thay đổi sau">
                <div style="font-size:12.5px;color:#64748b;margin-top:6px;">
                    Bạn có thể để trống hoặc chọn nhanh mức dự kiến bên dưới và chỉnh sửa lại sau trong Hồ sơ.
                </div>
                <div class="preset-chips" style="margin-top:8px;">
                    <button type="button" class="preset-chip" style="border:1px solid #cbd5e1;cursor:pointer;" onclick="setBudgetPreset('5000000')">5 triệu</button>
                    <button type="button" class="preset-chip" style="border:1px solid #cbd5e1;cursor:pointer;" onclick="setBudgetPreset('10000000')">10 triệu</button>
                    <button type="button" class="preset-chip" style="border:1px solid #cbd5e1;cursor:pointer;" onclick="setBudgetPreset('15000000')">15 triệu</button>
                    <button type="button" class="preset-chip" style="border:1px solid #cbd5e1;cursor:pointer;" onclick="setBudgetPreset('20000000')">20 triệu</button>
                    <button type="button" class="preset-chip" style="border:1px solid #cbd5e1;cursor:pointer;" onclick="setBudgetPreset('')">Để sau</button>
                </div>
            </div>

            <div class="form-grid">
                <div class="form-group-ui">
                    <label class="form-label-ui" for="password">Mật khẩu</label>
                    <input class="form-input-ui" id="password" type="password" name="password"
                           required minlength="6" maxlength="50" placeholder="Từ 6 đến 50 ký tự">
                </div>

                <div class="form-group-ui">
                    <label class="form-label-ui" for="confirmPassword">Xác nhận mật khẩu</label>
                    <input class="form-input-ui" id="confirmPassword" type="password" name="confirmPassword"
                           required minlength="6" maxlength="50" placeholder="Nhập lại mật khẩu">
                </div>
            </div>

            <button class="btn-primary-ui" type="submit" style="width:100%;">Tạo tài khoản</button>
        </form>

        <p style="margin:18px 0 0;font-size:14px;color:#64748b;text-align:center;">
            Đã có tài khoản?
            <a style="color:#1d4ed8;font-weight:700;text-decoration:none;" href="${pageContext.request.contextPath}/login">
                Đăng nhập ngay
            </a>
        </p>
    </section>

    <script>
        function setBudgetPreset(val) {
            var el = document.getElementById('monthlyBudgetLimit');
            if (el) { el.value = val; }
        }
    </script>
</body>
</html>
