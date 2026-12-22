<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Tra cứu tiến độ" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<div class="page-header"><div><h1>Tiến độ sửa chữa</h1></div></div>
<c:choose>
    <c:when test="${not empty trackError}">
        <div class="alert alert-danger"><span><c:out value="${trackError}"/></span></div>
    </c:when>
    <c:otherwise>
        <div class="card">
            <div class="card-title">
                <span>${order.orderCode} <span class="license-plate" style="font-size:0.85rem;padding:2px 8px;"><c:out value="${order.licensePlate}"/></span></span>
                <span class="badge badge-${order.status}">${order.statusLabel}</span>
            </div>
            <p class="page-subtitle" style="margin-bottom:16px;"><c:out value="${order.vehicleInfo}"/></p>
            <c:set var="st" value="${order.status}"/>
            <div class="stepper">
                <div class="step-item ${st == 'RECEIVED' ? 'current' : 'done'}">1. Tiếp nhận</div>
                <div class="step-item ${st == 'DIAGNOSING' ? 'current' : (st == 'RECEIVED' ? '' : 'done')}">2. Kiểm tra</div>
                <div class="step-item ${st == 'REPAIRING' ? 'current' : (st == 'COMPLETED' || st == 'PAID' ? 'done' : '')}">3. Đang sửa chữa</div>
                <div class="step-item ${st == 'COMPLETED' ? 'current' : (st == 'PAID' ? 'done' : '')}">4. Hoàn thành</div>
                <div class="step-item ${st == 'PAID' ? 'done' : ''}">5. Đã thanh toán</div>
            </div>
            <div>Tiếp nhận: <strong><fmt:formatDate value="${order.receivedAt}" pattern="dd/MM/yyyy HH:mm"/></strong></div>
            <div>Kỹ thuật viên: <strong><c:out value="${not empty order.mechanicName ? order.mechanicName : 'Chờ phân công'}"/></strong></div>
            <div>Chẩn đoán: <c:out value="${not empty order.diagnosis ? order.diagnosis : 'Đang cập nhật'}"/></div>
        </div>
        <jsp:include page="/WEB-INF/views/common/inspection-view.jsp"/>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/footer.jsp" %>
