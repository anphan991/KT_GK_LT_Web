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
            <div class="hero-eyebrow">Quản lý nguồn tiền</div>
            <h1>Ví và tài khoản cá nhân</h1>
            <p>Tổng số dư hiện tại trên tất cả nguồn tiền: <strong class="num-tabular"><c:out value="${formattedTotalBalance}"/></strong>.</p>
        </div>
        <div class="hero-actions">
            <a class="btn-primary-ui btn-hero-white" href="${pageContext.request.contextPath}/dashboard">Về trang tổng quan</a>
            <a class="btn-secondary-ui btn-hero-glass" href="${pageContext.request.contextPath}/tasks">Danh sách nhiệm vụ</a>
        </div>
    </section>

    <c:if test="${not empty errorMessage}">
        <div class="alert-banner alert-danger" role="alert"><c:out value="${errorMessage}"/></div>
    </c:if>

    <div class="dashboard-split">
        <section class="finance-panel">
            <div class="finance-panel-header">
                <div class="finance-panel-title">
                    <h2><c:out value="${editMode ? 'Cập nhật nguồn tiền' : 'Thêm nguồn tiền mới'}"/></h2>
                    <p>Quản lý tiền mặt, tài khoản ngân hàng hoặc quỹ tiết kiệm.</p>
                </div>
                <c:if test="${editMode}">
                    <a class="btn-secondary-ui btn-sm-ui" href="${pageContext.request.contextPath}/wallets">Hủy sửa</a>
                </c:if>
            </div>
            <div class="panel-body">
                <form method="post" action="${pageContext.request.contextPath}/wallets/save">
                    <c:if test="${editMode}">
                        <input type="hidden" name="walletId" value="${walletForm.walletId}">
                    </c:if>

                    <div class="form-group-ui">
                        <label class="form-label-ui" for="walletName">Tên nguồn tiền</label>
                        <input class="form-input-ui" id="walletName" name="walletName" type="text" maxlength="100" required
                               value="<c:out value='${walletForm.walletName}'/>" placeholder="Ví dụ: Ví MoMo cá nhân">
                    </div>

                    <div class="form-grid">
                        <div class="form-group-ui">
                            <label class="form-label-ui" for="walletType">Loại nguồn tiền</label>
                            <select class="form-select-ui" id="walletType" name="walletType">
                                <option value="CASH" ${walletForm.walletType == 'CASH' ? 'selected' : ''}>Tiền mặt</option>
                                <option value="BANK" ${walletForm.walletType == 'BANK' ? 'selected' : ''}>Ngân hàng</option>
                                <option value="SAVING" ${walletForm.walletType == 'SAVING' ? 'selected' : ''}>Tiết kiệm</option>
                                <option value="EWALLET" ${walletForm.walletType == 'EWALLET' ? 'selected' : ''}>Ví điện tử</option>
                            </select>
                        </div>
                        <div class="form-group-ui">
                            <label class="form-label-ui" for="balance">Số dư hiện tại (VNĐ)</label>
                            <input class="form-input-ui" id="balance" name="balance" type="number" min="0" step="10000" required
                                   value="<c:out value='${walletForm.balance != null ? walletForm.balance.longValue() : 0}'/>">
                        </div>
                    </div>

                    <div class="form-group-ui">
                        <label class="form-label-ui" for="accountRef">Ghi chú hoặc số tài khoản</label>
                        <input class="form-input-ui" id="accountRef" name="accountRef" type="text" maxlength="50"
                               value="<c:out value='${walletForm.accountRef}'/>" placeholder="Ví dụ: VCB 1029481204">
                    </div>

                    <button class="btn-primary-ui" type="submit" style="width:100%;">
                        <c:out value="${editMode ? 'Lưu cập nhật ví' : 'Thêm nguồn tiền'}"/>
                    </button>
                </form>
            </div>
        </section>

        <section class="finance-panel">
            <div class="finance-panel-header">
                <div class="finance-panel-title">
                    <h2>Danh sách ví đang quản lý (${wallets.size()})</h2>
                    <p>Các nguồn tiền liên kết với nhiệm vụ thu chi của bạn.</p>
                </div>
            </div>
            <div class="panel-body">
                <div class="wallet-list">
                    <c:forEach var="w" items="${wallets}">
                        <div class="wallet-item" style="align-items:center;">
                            <div>
                                <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
                                    <strong style="font-size:15px;"><c:out value="${w.walletName}"/></strong>
                                    <span class="badge-ui badge-brand"><c:out value="${w.walletTypeLabel}"/></span>
                                    <span class="badge-ui badge-neutral">${w.taskCount} nhiệm vụ</span>
                                </div>
                                <div style="font-size:13px;color:#64748b;margin-top:3px;">
                                    Tham chiếu: <c:out value="${not empty w.accountRef ? w.accountRef : 'Không có'}"/>
                                </div>
                            </div>
                            <div style="text-align:right;display:flex;flex-direction:column;gap:8px;align-items:flex-end;">
                                <strong class="num-tabular" style="font-size:17px;color:#1d4ed8;"><c:out value="${w.formattedBalance}"/></strong>
                                <div style="display:flex;gap:6px;">
                                    <a class="btn-secondary-ui btn-sm-ui"
                                       href="${pageContext.request.contextPath}/wallets?editId=${w.walletId}">Sửa</a>
                                    <form method="post" action="${pageContext.request.contextPath}/wallets/delete" style="margin:0;">
                                        <input type="hidden" name="id" value="${w.walletId}">
                                        <button type="submit" class="btn-danger-ui btn-sm-ui">Xóa</button>
                                    </form>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </section>
    </div>
</body>
</html>
