<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Đặt lịch sửa chữa" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>Đặt lịch Bảo dưỡng &amp; Sửa chữa</h1>
        <p class="page-subtitle">Hệ thống tự động kiểm tra tình trạng quá tải khung giờ (tối đa 3 xe/khung giờ)</p>
    </div>
    <a class="btn btn-outline" href="${pageContext.request.contextPath}/customer/vehicles">+ Thêm xe mới</a>
</div>

<c:choose>
    <c:when test="${empty vehicles}">
        <div class="card text-center" style="padding:40px;">
            <h3 style="margin-bottom:8px;">Bạn chưa đăng ký phương tiện nào</h3>
            <p class="page-subtitle" style="margin-bottom:18px;">Vui lòng thêm thông tin xe của bạn trước khi đặt lịch sửa chữa.</p>
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/customer/vehicles">Thêm xe ngay <svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg></a>
        </div>
    </c:when>
    <c:otherwise>
        <form method="post" action="${pageContext.request.contextPath}/customer/booking">
            <div class="booking-layout">
                <div>
                    <div class="card">
                        <div class="card-title">Bước 1: Chọn xe &amp; Thời gian hẹn</div>
                        <div class="form-grid">
                            <div class="form-group">
                                <label>Xe cần bảo dưỡng / sửa chữa *</label>
                                <select class="form-control" name="vehicleId" required>
                                    <c:forEach var="v" items="${vehicles}">
                                        <option value="${v.id}" ${preselectedVehicleId == v.id ? 'selected' : ''}>${v.displayName}</option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="form-group">
                                <label>Ngày hẹn *</label>
                                <input class="form-control" type="date" name="appointmentDate" min="${minDate}" value="${minDate}" required>
                            </div>
                        </div>

                        <div class="form-group" style="margin-bottom:0;">
                            <label>Chọn khung giờ tiếp nhận *</label>
                            <div class="slot-grid">
                                <label class="slot-option">
                                    <input type="radio" name="timeSlot" value="08:00" checked>
                                    <span class="slot-label">08:00 <small>08:00 – 09:30</small></span>
                                </label>
                                <label class="slot-option">
                                    <input type="radio" name="timeSlot" value="09:30">
                                    <span class="slot-label">09:30 <small>09:30 – 11:00</small></span>
                                </label>
                                <label class="slot-option">
                                    <input type="radio" name="timeSlot" value="11:00">
                                    <span class="slot-label">11:00 <small>11:00 – 12:30</small></span>
                                </label>
                                <label class="slot-option">
                                    <input type="radio" name="timeSlot" value="13:30">
                                    <span class="slot-label">13:30 <small>13:30 – 15:00</small></span>
                                </label>
                                <label class="slot-option">
                                    <input type="radio" name="timeSlot" value="15:00">
                                    <span class="slot-label">15:00 <small>15:00 – 16:30</small></span>
                                </label>
                                <label class="slot-option">
                                    <input type="radio" name="timeSlot" value="16:30">
                                    <span class="slot-label">16:30 <small>16:30 – 18:00</small></span>
                                </label>
                            </div>
                        </div>
                    </div>

                    <div class="card">
                        <div class="card-title">Bước 2: Chọn hạng mục dịch vụ *</div>
                        <div class="checkbox-list">
                            <c:forEach var="s" items="${services}">
                                <label class="checkbox-item">
                                    <input type="checkbox" name="serviceIds" value="${s.id}"
                                           data-price="${s.price}" data-minutes="${s.estimatedMinutes}"
                                           ${preselectedServiceId == s.id ? 'checked' : ''}>
                                    <img class="booking-srv-thumb"
                                         src="${not empty s.imageUrl ? s.imageUrl : pageContext.request.contextPath.concat('/assets/images/').concat(s.imageFileName)}" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/images/${s.imageFileName}'"
                                         alt="${s.name}">
                                    <div style="flex:1;">
                                        <div style="font-weight:700;font-size:0.9rem;color:#101c18;">${s.name}</div>
                                        <div style="font-size:0.76rem;color:#5a6a63;margin-top:2px;">
                                            ${s.category} • ~${s.estimatedMinutes} phút
                                        </div>
                                        <div style="font-weight:800;color:#0b6b50;font-size:0.9rem;margin-top:3px;">
                                            <fmt:formatNumber value="${s.price}" type="number" groupingUsed="true"/> đ
                                        </div>
                                    </div>
                                </label>
                            </c:forEach>
                        </div>
                    </div>

                    <div class="card">
                        <div class="card-title">Bước 3: Mô tả triệu chứng / Yêu cầu thêm</div>
                        <div class="form-group" style="margin-bottom:0;">
                            <textarea class="form-control" name="notes"
                                      placeholder="Mô tả tình trạng xe (VD: phanh trước kêu rít nhẹ, đèn Check Engine sáng, điều hòa lạnh yếu...)"><c:out value="${prefilledNotes}"/></textarea>
                        </div>
                    </div>
                </div>

                <div class="card booking-summary">
                    <div class="card-title">Tóm tắt Lịch hẹn</div>
                    <div style="display:flex;justify-content:space-between;padding:9px 0;border-bottom:1px solid #edf2ef;">
                        <span style="color:#5a6a63;">Số hạng mục đã chọn</span>
                        <strong id="selectedCount">0 dịch vụ</strong>
                    </div>
                    <div style="display:flex;justify-content:space-between;padding:9px 0;border-bottom:1px solid #edf2ef;">
                        <span style="color:#5a6a63;">Thời gian dự kiến</span>
                        <strong id="estimatedMinutes">~0 phút</strong>
                    </div>
                    <div style="padding:16px 0;">
                        <div style="font-size:0.82rem;color:#5a6a63;">Tổng tiền công dự kiến</div>
                        <div id="estimatedTotal" style="font-size:1.75rem;font-weight:800;color:#0b6b50;margin-top:4px;">0 đ</div>
                        <div style="font-size:0.76rem;color:#8b9a94;margin-top:4px;">
                            * Chưa bao gồm phụ tùng thay thế phát sinh sau khi KTV kiểm tra thực tế.
                        </div>
                    </div>
                    <button type="submit" class="btn btn-primary" style="width:100%;padding:12px;font-size:0.96rem;">
                        Xác nhận Đặt lịch <svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg>
                    </button>
                </div>
            </div>
        </form>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
