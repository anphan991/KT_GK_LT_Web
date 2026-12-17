<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title><c:out value="${pageTitle}"/></title>
</head>
<body>
    <div style="margin-bottom:16px;display:flex;gap:10px;flex-wrap:wrap;justify-content:space-between;">
        <a class="btn-secondary-ui" href="${pageContext.request.contextPath}/dashboard">Về trang tổng quan</a>
        <a class="btn-primary-ui" href="${pageContext.request.contextPath}/wallets">Quản lý ví tiền</a>
    </div>

    <section class="detail-card" style="margin-bottom:20px;">
        <div class="detail-two-col">
            <div style="text-align:center;padding:24px;border:1px solid #e2e8f0;border-radius:16px;background:#f8fafc;">
                <img src="${pageContext.request.contextPath}/${profileUser.safeAvatar}" alt="Avatar"
                     style="width:128px;height:128px;border-radius:999px;object-fit:cover;border:4px solid #dbeafe;">
                <h2 style="margin:14px 0 4px;font-size:20px;"><c:out value="${profileUser.displayName}"/></h2>
                <div style="color:#64748b;font-size:13.5px;">@<c:out value="${profileUser.username}"/></div>
                <div style="margin-top:14px;display:grid;gap:8px;">
                    <span class="badge-ui badge-brand" style="justify-content:center;">Hạn mức tháng: <c:out value="${profileUser.formattedBudgetLimit}"/></span>
                    <span class="badge-ui badge-income" style="justify-content:center;">Tổng số dư ví: <c:out value="${formattedTotalBalance}"/></span>
                </div>
            </div>

            <div>
                <h1 style="margin:0 0 6px;font-size:24px;">Cập nhật hồ sơ cá nhân</h1>
                <p style="margin:0 0 18px;color:#64748b;font-size:14px;">Quản lý thông tin liên hệ, ảnh đại diện và hạn mức chi tiêu tháng.</p>

                <c:if test="${not empty errorMessage}">
                    <div class="alert-banner alert-danger" role="alert"><c:out value="${errorMessage}"/></div>
                </c:if>

                <form method="post" action="${pageContext.request.contextPath}/profile" enctype="multipart/form-data">
                    <div class="form-grid">
                        <div class="form-group-ui">
                            <label class="form-label-ui" for="fullname">Họ và tên</label>
                            <input class="form-input-ui" id="fullname" name="fullname" type="text" required
                                   value="<c:out value='${profileUser.fullname}'/>">
                        </div>
                        <div class="form-group-ui">
                            <label class="form-label-ui" for="phone">Số điện thoại</label>
                            <input class="form-input-ui" id="phone" name="phone" type="text"
                                   value="<c:out value='${profileUser.phone}'/>">
                        </div>
                    </div>

                    <div class="form-grid">
                        <div class="form-group-ui">
                            <label class="form-label-ui" for="email">Email</label>
                            <input class="form-input-ui" id="email" name="email" type="email" required
                                   value="<c:out value='${profileUser.email}'/>">
                        </div>
                        <div class="form-group-ui">
                            <label class="form-label-ui" for="monthlyBudgetLimit">Hạn mức chi tháng (VNĐ)</label>
                            <input class="form-input-ui" id="monthlyBudgetLimit" name="monthlyBudgetLimit" type="number" min="100000" step="100000" required
                                   value="<c:out value='${profileUser.monthlyBudgetLimit.longValue()}'/>">
                        </div>
                    </div>

                    <div class="form-grid">
                        <div class="form-group-ui">
                            <label class="form-label-ui" for="newPassword">Mật khẩu mới (để trống nếu giữ nguyên)</label>
                            <input class="form-input-ui" id="newPassword" name="newPassword" type="password" placeholder="Từ 6 đến 50 ký tự">
                        </div>
                        <div class="form-group-ui">
                            <label class="form-label-ui" for="avatarFile">Đổi ảnh đại diện</label>
                            <input class="form-input-ui" id="avatarFile" name="avatarFile" type="file" accept="image/*" style="padding:7px;">
                        </div>
                    </div>

                    <button class="btn-primary-ui" type="submit">Lưu thông tin hồ sơ</button>
                </form>
            </div>
        </div>
    </section>

    <section class="finance-panel">
        <div class="finance-panel-header">
            <div class="finance-panel-title">
                <h2>Nguồn tiền đang liên kết</h2>
                <p>Xem nhanh số dư các ví cá nhân.</p>
            </div>
            <a class="topbar-link" href="${pageContext.request.contextPath}/wallets">Thêm hoặc sửa ví</a>
        </div>
        <div class="panel-body">
            <div class="wallet-grid">
                <c:forEach var="w" items="${wallets}">
                    <div class="wallet-card" style="padding:16px;">
                        <div style="display:flex;justify-content:space-between;align-items:center;">
                            <span class="badge-ui badge-brand"><c:out value="${w.walletTypeLabel}"/></span>
                            <span style="font-size:12px;color:#64748b;">${w.taskCount} nhiệm vụ</span>
                        </div>
                        <strong style="font-size:15px;"><c:out value="${w.walletName}"/></strong>
                        <div class="num-tabular" style="font-size:18px;font-weight:800;color:#1d4ed8;"><c:out value="${w.formattedBalance}"/></div>
                    </div>
                </c:forEach>
            </div>
        </div>
    </section>
</body>
</html>
