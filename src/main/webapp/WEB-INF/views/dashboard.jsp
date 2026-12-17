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
            <div class="hero-eyebrow">Bảng điều khiển MyLedger</div>
            <h1>Tổng quan tài chính cá nhân</h1>
            <p>
                Xin chào <strong><c:out value="${dashboardUser.displayName}"/></strong>, hạn mức chi tiêu tháng hiện tại là
                <strong><c:out value="${dashboardUser.formattedBudgetLimit}"/></strong>.
            </p>
        </div>
        <div class="hero-actions">
            <a class="btn-primary-ui btn-hero-white" href="${pageContext.request.contextPath}/tasks/new">+ Thêm nhiệm vụ</a>
            <a class="btn-secondary-ui btn-hero-glass" href="${pageContext.request.contextPath}/categories/new">+ Thêm danh mục</a>
            <a class="btn-secondary-ui btn-hero-glass" href="${pageContext.request.contextPath}/wallets">Quản lý ví</a>
            <c:if test="${dashboardUser.admin}">
                <a class="btn-secondary-ui btn-hero-glass" href="${pageContext.request.contextPath}/admin/dashboard">Quản trị hệ thống</a>
            </c:if>
        </div>
    </section>

    <form class="filter-panel" method="get" action="${pageContext.request.contextPath}/dashboard">
        <div class="filter-row">
            <div class="filter-group">
                <label for="startDate">Từ ngày bắt đầu</label>
                <input id="startDate" name="startDate" type="date" class="form-input-ui"
                       value="<c:out value='${startDate}'/>">
            </div>
            <div class="filter-group">
                <label for="endDate">Đến ngày kết thúc</label>
                <input id="endDate" name="endDate" type="date" class="form-input-ui"
                       value="<c:out value='${endDate}'/>">
            </div>
            <button type="submit" class="btn-primary-ui">Lọc dữ liệu</button>
            <a class="btn-secondary-ui" href="${pageContext.request.contextPath}/dashboard">Xem tất cả</a>
        </div>

        <div class="preset-strip">
            <div class="preset-chips">
                <span style="font-size:12.5px;color:#64748b;font-weight:600;">Lọc nhanh:</span>
                <a class="preset-chip" href="${pageContext.request.contextPath}/dashboard">Tất cả</a>
                <a class="preset-chip" href="${pageContext.request.contextPath}/dashboard?startDate=2026-12-01&endDate=2026-12-31">Tháng 12/2026</a>
                <a class="preset-chip" href="${pageContext.request.contextPath}/dashboard?startDate=2026-11-01&endDate=2026-11-30">Tháng 11/2026</a>
                <a class="preset-chip" href="${pageContext.request.contextPath}/dashboard?startDate=2026-10-01&endDate=2026-12-31">Quý 4/2026</a>
                <a class="preset-chip" href="${pageContext.request.contextPath}/dashboard?startDate=2026-09-01&endDate=2026-12-31">Học kỳ 1 (09-12/2026)</a>
            </div>
            <div style="font-size:13px;color:#475569;">
                <c:choose>
                    <c:when test="${not empty startDate or not empty endDate}">
                        Khoảng lọc:
                        <strong><c:out value="${not empty startDate ? startDate : 'Đầu kỳ'}"/></strong>
                        đến
                        <strong><c:out value="${not empty endDate ? endDate : 'Hiện tại'}"/></strong>
                    </c:when>
                    <c:otherwise>
                        Đang hiển thị toàn bộ dữ liệu tài chính
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </form>

    <c:if test="${not empty filterWarning}">
        <div class="alert-banner alert-warning" role="alert">
            <c:out value="${filterWarning}"/>
        </div>
    </c:if>

    <c:if test="${summary.budgetUsagePercent >= 85 or summary.overdueTasks > 0 or summary.overQuotaCount > 0}">
        <div class="alert-banner alert-warning" role="status">
            <strong>Cảnh báo tài chính:</strong>
            <span>
                <c:if test="${summary.budgetUsagePercent >= 85}">Chi tiêu đã đạt ${summary.budgetUsagePercent}% hạn mức tháng. </c:if>
                <c:if test="${summary.overQuotaCount > 0}">Có ${summary.overQuotaCount} danh mục vượt định mức đề ra. </c:if>
                <c:if test="${summary.overdueTasks > 0}">Có ${summary.overdueTasks} nhiệm vụ đã quá hạn cần xử lý.</c:if>
            </span>
        </div>
    </c:if>

    <section class="kpi-grid">
        <div class="kpi-card kpi-income">
            <div class="kpi-top">
                <span class="kpi-label">Tổng thu nhập kỳ lọc</span>
                <span class="kpi-icon" aria-hidden="true">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M12 19V5M5 12l7-7 7 7"/></svg>
                </span>
            </div>
            <div class="kpi-value"><c:out value="${summary.formattedTotalIncome}"/></div>
            <div class="kpi-sub"><span>Từ các khoản lương, học bổng</span></div>
        </div>

        <div class="kpi-card kpi-expense">
            <div class="kpi-top">
                <span class="kpi-label">Tổng chi tiêu kỳ lọc</span>
                <span class="kpi-icon" aria-hidden="true">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M12 5v14M5 12l7 7 7-7"/></svg>
                </span>
            </div>
            <div class="kpi-value"><c:out value="${summary.formattedTotalExpense}"/></div>
            <div class="kpi-sub"><span>Chiếm ${summary.budgetUsagePercent}% hạn mức tháng</span></div>
        </div>

        <div class="kpi-card kpi-balance">
            <div class="kpi-top">
                <span class="kpi-label">Chênh lệch thu chi</span>
                <span class="kpi-icon" aria-hidden="true">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M3 17l6-6 4 4 8-8"/></svg>
                </span>
            </div>
            <div class="kpi-value"><c:out value="${summary.formattedNetCashFlow}"/></div>
            <div class="kpi-sub">
                <span>Số dư ví: <strong><c:out value="${summary.formattedTotalWalletBalance}"/></strong></span>
                <span>Tiết kiệm: <strong>${summary.savingsRatePercent}%</strong></span>
            </div>
        </div>

        <div class="kpi-card">
            <div class="kpi-top">
                <span class="kpi-label">Tiến độ nhiệm vụ</span>
                <span class="kpi-icon" aria-hidden="true">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2"><path d="M9 11l3 3L22 4"/><path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"/></svg>
                </span>
            </div>
            <div class="kpi-value">${summary.completedTasks} / ${summary.totalTasks} hoàn thành</div>
            <div class="kpi-sub">
                <span>Chờ xử lý: <strong>${summary.pendingTasks}</strong></span>
                <span>Quá hạn: <strong>${summary.overdueTasks}</strong></span>
            </div>
        </div>
    </section>

    <div class="dashboard-insights">
        <section class="finance-panel">
            <div class="finance-panel-header">
                <div class="finance-panel-title">
                    <h2>Tương quan dòng tiền và tiến độ</h2>
                    <p>Tỷ trọng thu chi và mức độ hoàn thành kế hoạch trong kỳ.</p>
                </div>
            </div>
            <div class="panel-body">
                <div style="display:flex;justify-content:space-between;align-items:center;gap:12px;font-size:13.5px;font-weight:600;">
                    <span style="color:#047857;">Thu nhập: ${summary.incomeBarPercent}%</span>
                    <span style="color:#b91c1c;">Chi tiêu: ${summary.expenseBarPercent}%</span>
                </div>
                <div class="cashflow-stack" title="Tỷ trọng thu nhập và chi tiêu">
                    <div class="cashflow-in" style="width:${summary.incomeBarPercent}%;"></div>
                    <div class="cashflow-out" style="width:${summary.expenseBarPercent}%;"></div>
                </div>

                <div style="display:grid;grid-template-columns:120px 1fr;gap:18px;align-items:center;margin-top:16px;padding-top:16px;border-top:1px solid #f1f5f9;">
                    <div style="text-align:center;">
                        <c:set var="ringOffset" value="${220 - (220 * summary.completionPercent / 100)}"/>
                        <svg width="96" height="96" viewBox="0 0 88 88">
                            <circle cx="44" cy="44" r="35" fill="none" stroke="#e2e8f0" stroke-width="10"/>
                            <circle cx="44" cy="44" r="35" fill="none" stroke="#1d4ed8" stroke-width="10"
                                    stroke-linecap="round" stroke-dasharray="220" stroke-dashoffset="${ringOffset}"
                                    transform="rotate(-90 44 44)"/>
                            <text x="44" y="49" text-anchor="middle" font-size="16" font-weight="800" fill="#0f172a">
                                ${summary.completionPercent}%
                            </text>
                        </svg>
                    </div>
                    <div style="display:grid;gap:8px;font-size:13.5px;">
                        <div style="display:flex;justify-content:space-between;">
                            <span style="color:#64748b;">Tổng giá trị dự chi còn chờ:</span>
                            <strong class="num-tabular"><c:out value="${summary.formattedPendingAmountTotal}"/></strong>
                        </div>
                        <div style="display:flex;justify-content:space-between;">
                            <span style="color:#64748b;">Hạn mức chi tháng cài đặt:</span>
                            <strong class="num-tabular"><c:out value="${summary.formattedBudgetLimit}"/></strong>
                        </div>
                        <div style="display:flex;justify-content:space-between;">
                            <span style="color:#64748b;">Mức sử dụng ngân sách:</span>
                            <strong class="num-tabular">${summary.budgetUsagePercent}%</strong>
                        </div>
                    </div>
                </div>
            </div>
        </section>

        <section class="finance-panel">
            <div class="finance-panel-header">
                <div class="finance-panel-title">
                    <h2>Nhiệm vụ ưu tiên sắp đến hạn</h2>
                    <p>Cập nhật nhanh trạng thái các khoản đang chờ thực hiện.</p>
                </div>
                <a class="topbar-link" href="${pageContext.request.contextPath}/tasks?status=PENDING">Xem danh sách chờ</a>
            </div>
            <div class="panel-body">
                <c:choose>
                    <c:when test="${empty summary.upcomingTasks}">
                        <div style="padding:20px;text-align:center;color:#047857;background:#ecfdf5;border-radius:12px;font-weight:600;">
                            Tất cả nhiệm vụ trong kỳ lọc đã hoàn thành.
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="wallet-list">
                            <c:forEach var="ut" items="${summary.upcomingTasks}">
                                <div class="wallet-item">
                                    <div>
                                        <a style="font-weight:700;color:#0f172a;text-decoration:none;"
                                           href="${pageContext.request.contextPath}/tasks/detail?id=${ut.taskId}">
                                            <c:out value="${ut.title}"/>
                                        </a>
                                        <div style="font-size:12.5px;color:#64748b;margin-top:2px;">
                                            Hạn: <strong><c:out value="${ut.dueDate}"/></strong>,
                                            <span class="num-tabular"><c:out value="${ut.formattedAmount}"/></span>
                                        </div>
                                    </div>
                                    <form method="post" action="${pageContext.request.contextPath}/tasks/toggle-status">
                                        <input type="hidden" name="id" value="${ut.taskId}">
                                        <button type="submit" class="btn-secondary-ui btn-sm-ui">Hoàn thành</button>
                                    </form>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </section>
    </div>

    <div class="dashboard-split">
        <section class="finance-panel">
            <div class="finance-panel-header">
                <div class="finance-panel-title">
                    <h2>Nguồn tiền và ví cá nhân</h2>
                    <p>Phân bổ số dư hiện có theo từng nguồn tiền.</p>
                </div>
                <a class="topbar-link" href="${pageContext.request.contextPath}/wallets">Quản lý ví</a>
            </div>
            <div class="panel-body">
                <div class="wallet-list">
                    <c:forEach var="w" items="${summary.wallets}">
                        <div class="wallet-item">
                            <div>
                                <div style="font-weight:700;color:#0f172a;"><c:out value="${w.walletName}"/></div>
                                <div style="font-size:12.5px;color:#64748b;">
                                    <c:out value="${w.walletTypeLabel}"/>
                                    <c:if test="${not empty w.accountRef}">
                                        <span>(<c:out value="${w.accountRef}"/>)</span>
                                    </c:if>
                                </div>
                            </div>
                            <div class="num-tabular" style="font-weight:800;color:#1d4ed8;"><c:out value="${w.formattedBalance}"/></div>
                        </div>
                    </c:forEach>
                    <div style="padding:8px 2px 2px;">
                        <div style="display:flex;justify-content:space-between;font-size:13px;font-weight:700;">
                            <span>Mức dùng ngân sách tháng</span>
                            <span class="num-tabular">${summary.budgetUsagePercent}% / 100%</span>
                        </div>
                        <c:set var="barWidth" value="${summary.budgetUsagePercent > 100 ? 100 : summary.budgetUsagePercent}"/>
                        <c:set var="barClass" value="${summary.budgetUsagePercent > 100 ? 'danger' : (summary.budgetUsagePercent >= 80 ? 'warn' : '')}"/>
                        <div class="progress-track">
                            <div class="progress-fill ${barClass}" style="width: ${barWidth}%;"></div>
                        </div>
                    </div>
                </div>
            </div>
        </section>

        <section class="finance-panel">
            <div class="finance-panel-header">
                <div class="finance-panel-title">
                    <h2>Thống kê theo danh mục</h2>
                    <p>Số lượng nhiệm vụ, tỷ trọng giá trị và định mức theo danh mục.</p>
                </div>
                <a class="topbar-link" href="${pageContext.request.contextPath}/categories">Quản lý danh mục</a>
            </div>
            <div class="finance-table-wrap">
                <table class="finance-table">
                    <thead>
                        <tr>
                            <th>Danh mục</th>
                            <th>Loại</th>
                            <th>Nhiệm vụ</th>
                            <th>Tổng tiền</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty summary.categoryStats}">
                                <tr><td colspan="4" style="text-align:center;color:#64748b;padding:24px;">Không có phát sinh trong khoảng ngày đã chọn.</td></tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="cs" items="${summary.categoryStats}">
                                    <tr>
                                        <td>
                                            <a style="font-weight:700;text-decoration:none;color:#1d4ed8;display:inline-flex;align-items:center;gap:8px;"
                                               href="${pageContext.request.contextPath}/categories/detail?id=${cs.category.categoryId}">
                                                <span class="color-swatch-dot" style="background:<c:out value='${cs.category.iconColor}'/>;"></span>
                                                <c:out value="${cs.category.categoryName}"/>
                                            </a>
                                            <div class="progress-track" style="height:5px;margin-top:6px;">
                                                <div class="progress-fill ${cs.overQuota ? 'danger' : ''}" style="width:${cs.sharePercent}%;"></div>
                                            </div>
                                        </td>
                                        <td>
                                            <span class="badge-ui ${cs.category.flowType == 'INCOME' ? 'badge-income' : 'badge-expense'}">
                                                <c:out value="${cs.category.flowLabel}"/>
                                            </span>
                                        </td>
                                        <td><strong>${cs.taskCount}</strong></td>
                                        <td class="num-tabular">
                                            <strong><c:out value="${cs.formattedTotalAmount}"/></strong>
                                            <c:if test="${cs.quotaUsagePercent > 0}">
                                                <div style="font-size:11.5px;color:${cs.overQuota ? '#b91c1c' : '#64748b'};">
                                                    ${cs.quotaUsagePercent}% định mức
                                                </div>
                                            </c:if>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </section>
    </div>

    <section class="finance-panel">
        <div class="finance-panel-header">
            <div class="finance-panel-title">
                <h2>Nhiệm vụ tài chính trong khoảng lọc</h2>
                <p>Nhấn vào ảnh thu nhỏ để phóng to biên lai hoặc mở trang chi tiết nhiệm vụ.</p>
            </div>
            <a class="btn-secondary-ui btn-sm-ui" href="${pageContext.request.contextPath}/tasks">Xem tất cả nhiệm vụ</a>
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
                        <c:when test="${empty summary.filteredTasks}">
                            <tr>
                                <td colspan="8" style="text-align:center;color:#64748b;padding:30px;">
                                    Không có nhiệm vụ nào trong khoảng ngày đã chọn.
                                </td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <c:forEach var="t" items="${summary.filteredTasks}">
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
                                    <td class="col-nowrap">
                                        <a class="btn-secondary-ui btn-sm-ui"
                                           href="${pageContext.request.contextPath}/tasks/detail?id=${t.taskId}">Chi tiết</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>
    </section>
</body>
</html>
