<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<header class="site-topbar">
    <div class="topbar-inner">
        <a class="brand-link" href="${ctx}/home">
            <span class="brand-logo-box" aria-hidden="true">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2">
                    <rect x="3" y="5" width="18" height="14" rx="3" />
                    <path d="M16 12h5" />
                    <circle cx="16.5" cy="12" r="1.2" fill="currentColor" />
                </svg>
            </span>
            <span>MyLedger</span>
        </a>

        <nav class="topbar-nav" aria-label="Điều hướng chính">
            <c:if test="${empty sessionScope.currentUser}">
                <a class="${activeNav eq 'home' ? 'active' : ''}" href="${ctx}/home">Trang chủ</a>
                <a class="${activeNav eq 'products' ? 'active' : ''}" href="${ctx}/products">Sản phẩm</a>
            </c:if>
            <c:if test="${not empty sessionScope.currentUser}">
                <a class="${activeNav eq 'dashboard' ? 'active' : ''}" href="${ctx}/dashboard">Tổng quan</a>
                <a class="${activeNav eq 'tasks' ? 'active' : ''}" href="${ctx}/tasks">Nhiệm vụ</a>
                <a class="${activeNav eq 'categories' ? 'active' : ''}" href="${ctx}/categories">Danh mục</a>
                <a class="${activeNav eq 'wallets' ? 'active' : ''}" href="${ctx}/wallets">Ví tiền</a>
                <c:if test="${sessionScope.currentUser.admin}">
                    <a class="${activeNav eq 'admin' ? 'active' : ''}" href="${ctx}/admin/dashboard">Quản trị</a>
                </c:if>
            </c:if>
        </nav>

        <div class="topbar-actions">
            <c:choose>
                <c:when test="${not empty sessionScope.currentUser}">
                    <a class="profile-pill ${activeNav eq 'profile' ? 'active' : ''}" href="${ctx}/profile" title="Hồ sơ cá nhân">
                        <img src="${ctx}/${sessionScope.currentUser.safeAvatar}" alt="Avatar" />
                        <span>Profile (<c:out value="${sessionScope.currentUser.displayName}" />)</span>
                    </a>
                    <a class="btn-secondary-ui btn-sm-ui" href="${ctx}/logout">Đăng xuất</a>
                </c:when>
                <c:otherwise>
                    <a class="btn-secondary-ui btn-sm-ui" href="${ctx}/login">Đăng nhập</a>
                    <a class="btn-primary-ui btn-sm-ui" href="${ctx}/register">Đăng ký</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>
