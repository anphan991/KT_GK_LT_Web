<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<section class="showcase-hero-card">
    <div>
        <div class="eyebrow-dark" style="margin-bottom: 10px;">Giới thiệu tính năng MyLedger</div>
        <h1>Làm chủ dòng tiền và kế hoạch chi tiêu</h1>
        <p>
            Trải nghiệm không gian quản lý tài chính cá nhân gọn nhẹ, bảo mật theo từng tài khoản và tích hợp lưu trữ chứng từ giao dịch trực tiếp trên web.
        </p>
    </div>
    <div style="display: flex; flex-wrap: wrap; gap: 10px;">
        <a class="hero-btn-primary" href="${pageContext.request.contextPath}/register">Tạo tài khoản miễn phí</a>
        <a class="hero-btn-glass" href="${pageContext.request.contextPath}/login">Đăng nhập ngay</a>
    </div>
</section>

<section class="showcase-grid">
    <article class="showcase-card">
        <div class="showcase-icon showcase-icon-blue" aria-hidden="true">
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M3 3v18h18" />
                <path d="M7 15l4-4 4 3 5-6" />
            </svg>
        </div>
        <h3>Theo dõi thu chi tập trung và trực quan</h3>
        <p>Tổng hợp thu nhập, chi tiêu, số dư ròng và tỷ lệ hoàn thành kế hoạch trong từng giai đoạn.</p>
        <ul class="showcase-list">
            <li>Lọc dữ liệu linh hoạt theo ngày bắt đầu và ngày kết thúc</li>
            <li>Cảnh báo tự động khi chi tiêu tiệm cận hạn mức tháng</li>
            <li>Theo dõi tách biệt từng ví tiền mặt và ngân hàng</li>
        </ul>
    </article>

    <article class="showcase-card">
        <div class="showcase-icon showcase-icon-teal" aria-hidden="true">
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="4" y="3" width="16" height="18" rx="2" />
                <path d="M8 8h8M8 12h8M8 16h5" />
            </svg>
        </div>
        <h3>Lưu trữ minh chứng và biên lai giao dịch</h3>
        <p>Đính kèm hình ảnh hóa đơn hoặc biên lai chuyển tiền trực tiếp vào từng nhiệm vụ tài chính.</p>
        <ul class="showcase-list">
            <li>Tải lên chứng từ rõ nét và lưu trữ an toàn trên máy chủ</li>
            <li>Xem trước và phóng to hóa đơn ngay trên trình duyệt</li>
            <li>Cập nhật nhanh trạng thái chờ xử lý hoặc hoàn thành</li>
        </ul>
    </article>

    <article class="showcase-card">
        <div class="showcase-icon showcase-icon-amber" aria-hidden="true">
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="9" />
                <path d="M12 7v5l3 3" />
            </svg>
        </div>
        <h3>Phân bổ danh mục và kiểm soát định mức</h3>
        <p>Tổ chức nhóm thu chi rõ ràng với tìm kiếm, bộ lọc và phân trang tiện lợi theo nhu cầu cá nhân.</p>
        <ul class="showcase-list">
            <li>Dữ liệu tài chính tách biệt hoàn toàn giữa các tài khoản</li>
            <li>Đặt hạn mức chi tiêu dự kiến linh hoạt khi đăng ký mới</li>
            <li>Xuất báo cáo giao dịch nhanh chóng để đối soát</li>
        </ul>
    </article>
</section>

<section class="panel-card" style="display: flex; align-items: center; justify-content: space-between; gap: 16px; flex-wrap: wrap;">
    <div>
        <h2 style="margin: 0 0 4px; font-size: 17px; font-weight: 700;">Sẵn sàng bắt đầu sổ thu chi của riêng bạn</h2>
        <p style="margin: 0; color: var(--muted); font-size: 13.5px;">
            Đăng ký tài khoản cá nhân để tự động khởi tạo ví tiền và danh mục mặc định.
        </p>
    </div>
    <div style="display: flex; gap: 10px; flex-wrap: wrap;">
        <a class="btn-secondary-ui" href="${pageContext.request.contextPath}/home">Quay lại trang chủ</a>
        <a class="btn-primary-ui" href="${pageContext.request.contextPath}/register">Đăng ký ngay</a>
    </div>
</section>
