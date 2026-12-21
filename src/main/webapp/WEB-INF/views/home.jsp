<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Trang chủ" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<section class="hero hero-photo">
    <div>
        <div class="hero-eyebrow">
            <span class="status-dot"></span>
            Đang mở cửa tiếp nhận xe • 07:30 – 18:00
        </div>
        <h1>
            Trung tâm Chăm sóc &amp; <span>Sửa chữa Ô tô</span> Chuẩn Hãng
        </h1>
        <p>
            Đặt lịch bảo dưỡng trực tuyến trong 30 giây, không chờ đợi. Theo dõi tiến độ sửa chữa
            theo thời gian thực cùng bảng giá công khai và phụ tùng chính hãng 100%.
        </p>

        <div class="hero-actions">
            <c:choose>
                <c:when test="${sessionScope.currentUser.role == 'CUSTOMER'}">
                    <a class="btn btn-accent" href="${pageContext.request.contextPath}/customer/booking">
                        Đặt lịch sửa chữa ngay <svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg>
                    </a>
                    <a class="btn btn-ghost-dark" href="${pageContext.request.contextPath}/customer/appointments">
                        Xem lịch hẹn của tôi
                    </a>
                </c:when>
                <c:when test="${sessionScope.currentUser.role == 'ADMIN'}">
                    <a class="btn btn-accent" href="${pageContext.request.contextPath}/admin/dashboard">
                        Mở Dashboard Quản trị <svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg>
                    </a>
                    <a class="btn btn-ghost-dark" href="${pageContext.request.contextPath}/admin/appointments">
                        Duyệt lịch hẹn
                    </a>
                </c:when>
                <c:when test="${sessionScope.currentUser.role == 'MECHANIC'}">
                    <a class="btn btn-accent" href="${pageContext.request.contextPath}/mechanic/orders">
                        Xem phiếu sửa chữa được giao <svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg>
                    </a>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-accent" href="${pageContext.request.contextPath}/register">
                        Đăng ký &amp; Đặt lịch ngay <svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg>
                    </a>
                    <a class="btn btn-ghost-dark" href="${pageContext.request.contextPath}/login">
                        Đăng nhập hệ thống
                    </a>
                </c:otherwise>
            </c:choose>
        </div>

        <div class="hero-metrics">
            <div>
                <div class="hero-metric-val">10+ Năm</div>
                <div class="hero-metric-lbl">Kinh nghiệm sửa chữa</div>
            </div>
            <div>
                <div class="hero-metric-val">5.000+</div>
                <div class="hero-metric-lbl">Lượt xe phục vụ</div>
            </div>
            <div>
                <div class="hero-metric-val">12 Tháng</div>
                <div class="hero-metric-lbl">Bảo hành phụ tùng</div>
            </div>
        </div>
    </div>

    <div class="hero-glass-card">
        <div style="font-size:0.78rem;color:#fbbf24;font-weight:800;letter-spacing:0.8px;margin-bottom:10px;">
            THÔNG TIN XƯỞNG DỊCH VỤ
        </div>
        <div class="hero-info-row">
            <div class="hero-info-icon">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/>
                </svg>
            </div>
            <div>
                <div style="font-weight:700;color:#fff;font-size:0.92rem;">Giờ làm việc linh hoạt</div>
                <div style="font-size:0.84rem;color:#cbd5e1;">Thứ 2 – Chủ Nhật: 07:30 – 18:00 (6 khung giờ hẹn/ngày)</div>
            </div>
        </div>
        <div class="hero-info-row">
            <div class="hero-info-icon">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72c.127.96.361 1.903.7 2.81a2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45c.907.339 1.85.573 2.81.7A2 2 0 0 1 22 16.92z"/>
                </svg>
            </div>
            <div>
                <div style="font-weight:700;color:#fff;font-size:0.92rem;">Hotline Cứu hộ 24/7</div>
                <div style="font-size:0.84rem;color:#cbd5e1;">0901 000 001 — Hỗ trợ kéo xe &amp; tư vấn kỹ thuật miễn phí</div>
            </div>
        </div>
        <div class="hero-info-row">
            <div class="hero-info-icon">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/>
                </svg>
            </div>
            <div>
                <div style="font-weight:700;color:#fff;font-size:0.92rem;">Địa chỉ Gara AutoGarage PRO</div>
                <div style="font-size:0.84rem;color:#cbd5e1;">182 Lê Duẩn, TP. Vinh, Nghệ An</div>
            </div>
        </div>
    </div>
</section>

<c:if test="${not empty dbError}">
    <div class="alert alert-danger">${dbError}</div>
</c:if>

<div class="process-grid">
    <div class="process-card">
        <div class="process-num">01</div>
        <h3 style="font-size:0.98rem;margin-bottom:4px;">Đặt lịch trực tuyến</h3>
        <p style="font-size:0.84rem;color:#64748b;">Chọn xe, khung giờ phù hợp và dịch vụ cần bảo dưỡng ngay trên web.</p>
    </div>
    <div class="process-card">
        <div class="process-num">02</div>
        <h3 style="font-size:0.98rem;margin-bottom:4px;">Tiếp nhận &amp; Chẩn đoán</h3>
        <p style="font-size:0.84rem;color:#64748b;">Kỹ thuật viên kiểm tra bằng máy OBD-II và báo giá rõ ràng trước khi làm.</p>
    </div>
    <div class="process-card">
        <div class="process-num">03</div>
        <h3 style="font-size:0.98rem;margin-bottom:4px;">Sửa chữa minh bạch</h3>
        <p style="font-size:0.84rem;color:#64748b;">Theo dõi từng bước xử lý, danh sách phụ tùng thay thế trực tiếp trên tài khoản.</p>
    </div>
    <div class="process-card">
        <div class="process-num">04</div>
        <h3 style="font-size:0.98rem;margin-bottom:4px;">Nghiệm thu &amp; Bảo hành</h3>
        <p style="font-size:0.84rem;color:#64748b;">Thanh toán linh hoạt, xuất hóa đơn chi tiết và lưu lịch sử bảo dưỡng lâu dài.</p>
    </div>
</div>

<div class="page-header" style="margin-bottom:14px;">
    <div>
        <h1>Bảng giá Dịch vụ Niêm yết</h1>
        <p class="page-subtitle">Bấm vào từng dịch vụ để xem quy trình thực hiện chi tiết, chính sách bảo hành và đặt lịch ngay</p>
    </div>
    <div class="search-box">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
        <input id="serviceSearchInput" class="form-control" type="text" placeholder="Tìm dịch vụ (VD: bảo dưỡng, phanh, điều hòa)...">
    </div>
</div>

<div class="filter-tabs">
    <button type="button" class="filter-tab active" data-filter-cat="ALL">Tất cả dịch vụ</button>
    <button type="button" class="filter-tab" data-filter-cat="Bảo dưỡng">Bảo dưỡng</button>
    <button type="button" class="filter-tab" data-filter-cat="Động cơ">Động cơ</button>
    <button type="button" class="filter-tab" data-filter-cat="Gầm - Phanh">Gầm - Phanh</button>
    <button type="button" class="filter-tab" data-filter-cat="Điện - Điều hòa">Điện - Điều hòa</button>
    <button type="button" class="filter-tab" data-filter-cat="Đồng sơn">Đồng sơn</button>
</div>

<div class="services-grid">
    <c:forEach var="s" items="${services}">
        <a class="service-card service-card-link" data-category="${s.category}"
           href="${pageContext.request.contextPath}/service-detail?id=${s.id}">
            <div class="service-thumb">
                <img src="${not empty s.imageUrl ? s.imageUrl : pageContext.request.contextPath.concat('/assets/images/').concat(s.imageFileName)}" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/images/${s.imageFileName}'" alt="${s.name}">
                <span class="service-thumb-cat">${s.category}</span>
                <span class="service-thumb-code">${s.serviceCode}</span>
            </div>
            <div class="service-body">
                <div>
                    <h3 class="service-title">${s.name}</h3>
                    <p class="service-desc">${s.description}</p>
                </div>
                <div class="service-footer">
                    <div class="service-meta">
                        <span class="service-duration"><svg class="ico" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg> Khoảng ${s.estimatedMinutes} phút</span>
                        <div class="service-price">
                            <fmt:formatNumber value="${s.price}" type="number" groupingUsed="true"/><span class="currency">đ</span>
                        </div>
                    </div>
                    <span class="service-cta" aria-hidden="true"><svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M9 6l6 6-6 6"/></svg></span>
                </div>
            </div>
        </a>
    </c:forEach>
</div>

<section class="gallery-section">
    <div class="page-header" style="margin-bottom:16px;">
        <div>
            <h2 style="font-size:1.45rem;font-weight:800;color:#0f172a;">Không gian Xưởng dịch vụ &amp; Trang thiết bị</h2>
            <p class="page-subtitle">Hệ thống khu vực chuyên biệt đạt tiêu chuẩn hãng tại AutoGarage PRO</p>
        </div>
    </div>

    <div class="gallery-grid">
        <div class="gallery-card">
            <img src="${pageContext.request.contextPath}/assets/images/hero-garage.jpg" alt="Khu cầu nâng bảo dưỡng">
            <div class="gallery-caption">
                <strong>Khu cầu nâng thủy lực chuẩn Châu Âu</strong>
                <span>Tiếp nhận đồng thời nhiều xe, không gian sạch sẽ chuyên nghiệp</span>
            </div>
        </div>
        <div class="gallery-card">
            <img src="https://images.pexels.com/photos/6870309/pexels-photo-6870309.jpeg?auto=compress&cs=tinysrgb&w=900" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/images/srv-engine.jpg'" alt="Chẩn đoán điện tử OBD-II">
            <div class="gallery-caption">
                <strong>Thiết bị chẩn đoán lỗi ECU / OBD-II</strong>
                <span>Đọc lỗi chính xác các dòng xe Toyota, Honda, Mazda, Ford, Hyundai...</span>
            </div>
        </div>
        <div class="gallery-card">
            <img src="https://images.pexels.com/photos/3807695/pexels-photo-3807695.jpeg?auto=compress&cs=tinysrgb&w=900" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/images/srv-brake.jpg'" alt="Khu kiểm tra gầm và phanh">
            <div class="gallery-caption">
                <strong>Khu bảo dưỡng Hệ thống Phanh &amp; Gầm</strong>
                <span>Kiểm tra độ dày má phanh, láng đĩa phanh &amp; cân bằng động chính xác</span>
            </div>
        </div>
        <div class="gallery-card">
            <img src="${pageContext.request.contextPath}/assets/images/srv-paint.jpg" alt="Phòng sơn hấp và chăm sóc sơn">
            <div class="gallery-caption">
                <strong>Phòng sơn sấy kín &amp; Đánh bóng phục hồi</strong>
                <span>Pha màu sơn vi tính chuẩn 100%, phủ bóng bảo vệ bền đẹp</span>
            </div>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
