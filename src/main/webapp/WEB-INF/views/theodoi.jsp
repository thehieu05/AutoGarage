<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="tieuDeTrang" value="Tra cứu tiến độ" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<div class="page-header"><div><h1>Tiến độ sửa chữa</h1></div></div>
<c:choose>
    <c:when test="${not empty loiTraCuu}">
        <div class="alert alert-danger"><span><c:out value="${loiTraCuu}"/></span></div>
    </c:when>
    <c:otherwise>
        <div class="card">
            <div class="card-title">
                <span>${phieu.maPhieu} <span class="license-plate" style="font-size:0.85rem;padding:2px 8px;"><c:out value="${phieu.bienSo}"/></span></span>
                <span class="badge badge-${phieu.trangThai}">${phieu.tenTrangThai}</span>
            </div>
            <p class="page-subtitle" style="margin-bottom:16px;"><c:out value="${phieu.thongTinXe}"/></p>
            <c:set var="st" value="${phieu.trangThai}"/>
            <div class="stepper">
                <div class="step-item ${st == 'RECEIVED' ? 'current' : 'done'}">1. Tiếp nhận</div>
                <div class="step-item ${st == 'DIAGNOSING' ? 'current' : (st == 'RECEIVED' ? '' : 'done')}">2. Kiểm tra</div>
                <div class="step-item ${st == 'REPAIRING' ? 'current' : (st == 'COMPLETED' || st == 'PAID' ? 'done' : '')}">3. Đang sửa chữa</div>
                <div class="step-item ${st == 'COMPLETED' ? 'current' : (st == 'PAID' ? 'done' : '')}">4. Hoàn thành</div>
                <div class="step-item ${st == 'PAID' ? 'done' : ''}">5. Đã thanh toán</div>
            </div>
            <div>Tiếp nhận: <strong><fmt:formatDate value="${phieu.ngayTiepNhan}" pattern="dd/MM/yyyy HH:mm"/></strong></div>
            <div>Kỹ thuật viên: <strong><c:out value="${not empty phieu.tenKyThuatVien ? phieu.tenKyThuatVien : 'Chờ phân công'}"/></strong></div>
            <div>Chẩn đoán: <c:out value="${not empty phieu.chanDoan ? phieu.chanDoan : 'Đang cập nhật'}"/></div>
        </div>
        <jsp:include page="/WEB-INF/views/common/suckhoexe.jsp"/>
    </c:otherwise>
</c:choose>
<%@ include file="/WEB-INF/views/common/footer.jsp" %>
