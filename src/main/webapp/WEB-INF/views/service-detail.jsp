<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="${service.name}" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div style="margin-bottom:18px;display:flex;align-items:center;gap:8px;font-size:0.88rem;color:#5a6a63;">
    <a href="${pageContext.request.contextPath}/home">Trang chủ</a>
    <span>/</span>
    <span>${service.category}</span>
    <span>/</span>
    <strong style="color:#101c18;">${service.name}</strong>
</div>

<div class="service-detail-hero">
    <div class="service-detail-media">
        <img src="${not empty service.imageUrl ? service.imageUrl : pageContext.request.contextPath.concat('/assets/images/').concat(service.imageFileName)}" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/images/${service.imageFileName}'"
             alt="${service.name}">
        <span class="service-media-badge">${service.category}</span>
    </div>

    <div class="service-detail-summary">
        <div style="display:flex;align-items:center;justify-content:space-between;gap:10px;margin-bottom:10px;">
            <span class="spec-pill">Mã dịch vụ: <strong>${service.serviceCode}</strong></span>
            <span class="badge badge-ACTIVE">Đang tiếp nhận</span>
        </div>

        <h1 style="font-size:1.75rem;font-weight:800;line-height:1.25;color:#101c18;margin-bottom:12px;">
            ${service.name}
        </h1>

        <p style="color:#465750;font-size:0.95rem;margin-bottom:20px;">
            ${service.description}
        </p>

        <div class="detail-price-box">
            <div>
                <div style="font-size:0.78rem;color:#5a6a63;font-weight:600;text-transform:uppercase;">Giá niêm yết tham khảo</div>
                <div style="font-size:1.9rem;font-weight:800;color:#0b6b50;">
                    <fmt:formatNumber value="${service.price}" type="number" groupingUsed="true"/> đ
                </div>
            </div>
            <div style="text-align:right;">
                <div style="font-size:0.78rem;color:#5a6a63;">Thời gian thực hiện</div>
                <div style="font-size:1.1rem;font-weight:800;color:#101c18;">~${service.estimatedMinutes} phút</div>
            </div>
        </div>

        <div class="detail-meta-list">
            <div class="detail-meta-item">
                <span class="meta-icon">&#128737;</span>
                <div>
                    <strong>Chính sách bảo hành</strong>
                    <div>${warrantyText}</div>
                </div>
            </div>
            <div class="detail-meta-item">
                <span class="meta-icon">&#128197;</span>
                <div>
                    <strong>Chu kỳ khuyến nghị</strong>
                    <div>${recommendedInterval}</div>
                </div>
            </div>
        </div>

        <div style="display:flex;gap:12px;flex-wrap:wrap;margin-top:22px;">
            <c:choose>
                <c:when test="${sessionScope.currentUser.role == 'CUSTOMER'}">
                    <a class="btn btn-primary" style="flex:1;padding:13px 20px;font-size:0.96rem;"
                       href="${pageContext.request.contextPath}/customer/booking?serviceId=${service.id}">
                        Đặt lịch dịch vụ này ngay <svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg>
                    </a>
                </c:when>
                <c:when test="${not empty sessionScope.currentUser}">
                    <a class="btn btn-outline" style="flex:1;padding:13px 20px;"
                       href="${pageContext.request.contextPath}/home">
                        <svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M19 12H5M11 18l-6-6 6-6"/></svg> Quay lại danh mục dịch vụ
                    </a>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-primary" style="flex:1;padding:13px 20px;font-size:0.96rem;"
                       href="${pageContext.request.contextPath}/login">
                        Đăng nhập để đặt lịch dịch vụ này <svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg>
                    </a>
                </c:otherwise>
            </c:choose>
            <a class="btn btn-outline" href="${pageContext.request.contextPath}/home"><svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M19 12H5M11 18l-6-6 6-6"/></svg> Trang chủ</a>
        </div>
    </div>
</div>

<div class="grid-2" style="margin-top:26px;">
    <div class="card">
        <div class="card-title">Quy trình thực hiện chi tiết tại AutoGarage PRO</div>
        <div class="checklist-steps">
            <c:forEach var="step" items="${checklistSteps}" varStatus="st">
                <div class="checklist-row">
                    <span class="checklist-num">0${st.count}</span>
                    <div style="font-size:0.92rem;color:#33443e;">${step}</div>
                </div>
            </c:forEach>
        </div>
    </div>

    <div class="card">
        <div class="card-title">Cam kết Chất lượng &amp; Minh bạch</div>
        <div class="checklist-steps">
            <div class="checklist-row">
                <span class="checklist-num" style="background:#ecfdf5;color:#059669;">&#10004;</span>
                <div>
                    <strong>Báo giá trước khi thực hiện</strong>
                    <div style="font-size:0.86rem;color:#5a6a63;">Mọi phụ tùng phát sinh đều được thông báo và chỉ thay thế khi có sự đồng ý của chủ xe.</div>
                </div>
            </div>
            <div class="checklist-row">
                <span class="checklist-num" style="background:#ecfdf5;color:#059669;">&#10004;</span>
                <div>
                    <strong>100% Phụ tùng chính hãng</strong>
                    <div style="font-size:0.86rem;color:#5a6a63;">Sử dụng dầu nhớt và linh kiện từ Castrol, Bosch, Denso, Brembo, Varta có tem nguồn gốc rõ ràng.</div>
                </div>
            </div>
            <div class="checklist-row">
                <span class="checklist-num" style="background:#ecfdf5;color:#059669;">&#10004;</span>
                <div>
                    <strong>Theo dõi tiến độ trực tuyến</strong>
                    <div style="font-size:0.86rem;color:#5a6a63;">Cập nhật liên tục 5 trạng thái từ tiếp nhận, chẩn đoán, sửa chữa đến xuất hóa đơn điện tử.</div>
                </div>
            </div>
            <div class="checklist-row">
                <span class="checklist-num" style="background:#ecfdf5;color:#059669;">&#10004;</span>
                <div>
                    <strong>Kỹ thuật viên tay nghề cao</strong>
                    <div style="font-size:0.86rem;color:#5a6a63;">Đội ngũ KTV trên 8 năm kinh nghiệm, trang bị máy quét lỗi OBD-II và cầu nâng chuẩn châu Âu.</div>
                </div>
            </div>
        </div>
    </div>
</div>

<c:if test="${not empty relatedServices}">
    <div style="margin-top:28px;">
        <div class="page-header" style="margin-bottom:16px;">
            <div>
                <h2 style="font-size:1.35rem;font-weight:800;">Các dịch vụ khác tại AutoGarage</h2>
                <p class="page-subtitle">Khám phá thêm các gói bảo dưỡng và chăm sóc xe chuyên sâu</p>
            </div>
        </div>
        <div class="services-grid">
            <c:forEach var="r" items="${relatedServices}" end="3">
                <a class="service-card service-card-link" href="${pageContext.request.contextPath}/service-detail?id=${r.id}">
                    <div class="service-thumb">
                        <img src="${not empty r.imageUrl ? r.imageUrl : pageContext.request.contextPath.concat('/assets/images/').concat(r.imageFileName)}" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/images/${r.imageFileName}'" alt="${r.name}">
                        <span class="service-thumb-cat">${r.category}</span>
                    </div>
                    <div class="service-body">
                        <div>
                            <h3 style="font-size:1.02rem;font-weight:700;margin-bottom:6px;color:#101c18;">${r.name}</h3>
                            <p style="font-size:0.84rem;color:#5a6a63;">${r.description}</p>
                        </div>
                        <div class="service-footer">
                            <div class="service-price">
                                <fmt:formatNumber value="${r.price}" type="number" groupingUsed="true"/> đ
                            </div>
                            <span style="font-size:0.82rem;font-weight:700;color:#0b6b50;">Xem chi tiết <svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg></span>
                        </div>
                    </div>
                </a>
            </c:forEach>
        </div>
    </div>
</c:if>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
