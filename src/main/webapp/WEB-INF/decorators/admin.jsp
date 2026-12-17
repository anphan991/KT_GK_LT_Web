<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title><c:out value="${empty pageTitle ? 'Quản trị hệ thống | MyLedger' : pageTitle}" /></title>
    <link rel="preconnect" href="https://fonts.googleapis.com" />
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin />
    <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700;800&display=swap" rel="stylesheet" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/site.css?v=24162004_05" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/admin.css?v=24162004_05" />
    <sitemesh:write property="head" />
</head>
<body class="admin-page">
    <c:set var="ctx" value="${pageContext.request.contextPath}" />
    <div class="admin-shell">
        <aside class="admin-sidebar">
            <a class="admin-brand" href="${ctx}/admin/dashboard">
                <span class="admin-brand-mark">
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2">
                        <rect x="3" y="5" width="18" height="14" rx="3" />
                        <path d="M16 12h5" />
                        <circle cx="16.5" cy="12" r="1.2" fill="currentColor" />
                    </svg>
                </span>
                <span>MyLedger Admin</span>
            </a>

            <div class="admin-profile">
                <img src="${ctx}/${sessionScope.currentUser.safeAvatar}" alt="Quản trị viên" />
                <div style="min-width: 0;">
                    <div class="admin-profile-name">
                        <c:out value="${sessionScope.currentUser.displayName}" />
                    </div>
                    <div class="admin-profile-role">ADMIN</div>
                </div>
            </div>

            <div class="admin-nav-label">Tổng quan</div>
            <nav>
                <a class="admin-link ${activeAdminNav eq 'dashboard' ? 'active' : ''}" href="${ctx}/admin/dashboard">
                    Bảng điều khiển Admin
                </a>
            </nav>

            <div class="admin-nav-label admin-nav-spacer">Quản trị hệ thống</div>
            <nav>
                <a class="admin-link ${activeAdminNav eq 'users' ? 'active' : ''}" href="${ctx}/admin/users">
                    Quản lý tài khoản
                </a>
                <a class="admin-link ${activeAdminNav eq 'user-new' ? 'active' : ''}" href="${ctx}/admin/users/new">
                    Thêm tài khoản mới
                </a>
                <a class="admin-link ${activeAdminNav eq 'categories' ? 'active' : ''}" href="${ctx}/admin/categories">
                    Danh mục mặc định
                </a>
            </nav>

            <div class="admin-nav-label admin-nav-spacer">Không gian cá nhân</div>
            <nav>
                <a class="admin-link" href="${ctx}/dashboard">Tổng quan cá nhân</a>
                <a class="admin-link" href="${ctx}/profile">Hồ sơ cá nhân</a>
                <a class="admin-link" href="${ctx}/home">Trang chủ</a>
                <a class="admin-link" href="${ctx}/logout">Đăng xuất</a>
            </nav>
        </aside>

        <div class="admin-workspace">
            <header class="admin-header">
                <h1>
                    <c:out value="${not empty adminHeading ? adminHeading : (empty pageHeading ? 'Quản trị hệ thống' : pageHeading)}" />
                </h1>
                <div class="admin-header-meta">
                    <span class="col-nowrap">
                        Quản trị viên: <strong style="color: #0f172a;"><c:out value="${sessionScope.currentUser.displayName}" /></strong>
                    </span>
                    <a class="btn-secondary-ui btn-sm-ui" href="${ctx}/dashboard">Về trang cá nhân</a>
                </div>
            </header>

            <main class="admin-main">
                <c:import url="/common/flash.jsp" />
                <sitemesh:write property="body" />
            </main>

            <c:import url="/common/user/footer.jsp" />
        </div>
    </div>
</body>
</html>
