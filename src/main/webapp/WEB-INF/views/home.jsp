<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<section class="home-hero-landing">
    <div class="home-hero-inner">
        <c:if test="${not empty flashSuccess}">
            <div class="alert-dark-glass alert-success">
                <c:out value="${flashSuccess}" />
            </div>
        </c:if>
        <c:if test="${not empty flashError}">
            <div class="alert-dark-glass alert-danger">
                <c:out value="${flashError}" />
            </div>
        </c:if>
        <c:if test="${not empty flashWarning}">
            <div class="alert-dark-glass alert-danger">
                <c:out value="${flashWarning}" />
            </div>
        </c:if>
        <c:if test="${not empty flashInfo}">
            <div class="alert-dark-glass alert-info">
                <c:out value="${flashInfo}" />
            </div>
        </c:if>

        <div class="hero-layout">
            <div>
                <c:choose>
                    <c:when test="${not empty sessionScope.currentUser}">
                        <h1>Xin chào, <c:out value="${sessionScope.currentUser.displayName}" />.</h1>
                        <p>
                            Không gian quản lý thu chi, ví tiền, danh mục và biên lai giao dịch cá nhân tập trung trên một nền tảng.
                        </p>
                    </c:when>
                    <c:otherwise>
                        <h1>Quản lý tài chính cá nhân.</h1>
                        <p>
                            Theo dõi thu chi, ví tiền, danh mục và biên lai giao dịch tập trung trên một nền tảng.
                        </p>
                    </c:otherwise>
                </c:choose>

                <div style="display: flex; flex-wrap: wrap; gap: 12px; margin-top: 8px;">
                    <c:choose>
                        <c:when test="${not empty sessionScope.currentUser}">
                            <a class="hero-btn-primary" href="${pageContext.request.contextPath}/dashboard">Mở tổng quan</a>
                            <a class="hero-btn-glass" href="${pageContext.request.contextPath}/tasks/new">+ Thêm nhiệm vụ</a>
                            <c:if test="${sessionScope.currentUser.admin}">
                                <a class="hero-btn-glass" href="${pageContext.request.contextPath}/admin/dashboard">Quản trị hệ thống</a>
                            </c:if>
                        </c:when>
                        <c:otherwise>
                            <a class="hero-btn-primary" href="${pageContext.request.contextPath}/login">Đăng nhập</a>
                            <a class="hero-btn-glass" href="${pageContext.request.contextPath}/register">Tạo tài khoản</a>
                            <a class="hero-btn-glass" href="${pageContext.request.contextPath}/products">Sản phẩm</a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <div class="hero-visual-art" aria-hidden="true">
                <div class="hero-visual-glow"></div>
                <svg class="hero-visual-svg" viewBox="0 0 420 300" fill="none" xmlns="http://www.w3.org/2000/svg">
                    <rect x="20" y="24" width="360" height="232" rx="22" fill="#131f33" stroke="rgba(148,163,184,0.22)" stroke-width="1.5" />
                    <rect x="44" y="46" width="84" height="10" rx="5" fill="#3b82f6" opacity="0.88" />
                    <rect x="314" y="46" width="42" height="10" rx="5" fill="#334155" />

                    <rect x="44" y="76" width="142" height="72" rx="12" fill="#1b2b45" stroke="rgba(148,163,184,0.14)" />
                    <circle cx="70" cy="106" r="14" fill="#2563eb" opacity="0.9" />
                    <rect x="94" y="96" width="70" height="8" rx="4" fill="#e2e8f0" opacity="0.82" />
                    <rect x="94" y="112" width="48" height="7" rx="3.5" fill="#64748b" />

                    <rect x="200" y="76" width="156" height="72" rx="12" fill="#1b2b45" stroke="rgba(148,163,184,0.14)" />
                    <rect x="220" y="114" width="16" height="22" rx="4" fill="#3b82f6" opacity="0.65" />
                    <rect x="244" y="102" width="16" height="34" rx="4" fill="#38bdf8" opacity="0.8" />
                    <rect x="268" y="92" width="16" height="44" rx="4" fill="#60a5fa" />
                    <rect x="292" y="106" width="16" height="30" rx="4" fill="#38bdf8" opacity="0.72" />
                    <rect x="316" y="88" width="16" height="48" rx="4" fill="#2563eb" />

                    <rect x="44" y="164" width="312" height="68" rx="12" fill="#1b2b45" stroke="rgba(148,163,184,0.14)" />
                    <path d="M62 212C94 198 118 202 152 188C186 174 222 194 260 182C296 171 316 178 338 170" stroke="#38bdf8" stroke-width="3" stroke-linecap="round" />
                    <circle cx="152" cy="188" r="4.5" fill="#60a5fa" />
                    <circle cx="260" cy="182" r="4.5" fill="#38bdf8" />

                    <g filter="drop-shadow(0 12px 20px rgba(0,0,0,0.4))">
                        <rect x="306" y="192" width="90" height="84" rx="18" fill="#1e293b" stroke="rgba(96,165,250,0.36)" stroke-width="1.5" />
                        <rect x="331" y="213" width="40" height="30" rx="7" stroke="#60a5fa" stroke-width="2.2" />
                        <circle cx="362" cy="228" r="3.5" fill="#38bdf8" />
                        <rect x="328" y="256" width="46" height="6" rx="3" fill="#475569" />
                    </g>
                </svg>
            </div>
        </div>

        <div class="home-glass-grid">
            <a class="home-glass-card" href="${pageContext.request.contextPath}/dashboard">
                <h3>Tổng quan tài chính</h3>
                <p>Thống kê thu chi và lọc số liệu theo ngày.</p>
            </a>
            <a class="home-glass-card" href="${pageContext.request.contextPath}/tasks">
                <h3>Quản lý nhiệm vụ</h3>
                <p>Theo dõi thu chi, tìm kiếm, phân trang.</p>
            </a>
            <a class="home-glass-card" href="${pageContext.request.contextPath}/tasks">
                <h3>Minh chứng biên lai</h3>
                <p>Xem và lưu ảnh chứng từ ngay trên web.</p>
            </a>
            <a class="home-glass-card" href="${pageContext.request.contextPath}/categories">
                <h3>Danh mục và ví</h3>
                <p>Kiểm soát định mức và các nguồn tiền.</p>
            </a>
        </div>
    </div>
</section>
