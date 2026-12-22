<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Xử lý Phiếu ${order.orderCode}" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-header">
    <div>
        <div style="display:flex;align-items:center;gap:12px;flex-wrap:wrap;">
            <h1>Phiếu: ${order.orderCode}</h1>
            <span class="license-plate">${order.licensePlate}</span>
        </div>
        <p class="page-subtitle">
            ${order.vehicleInfo} • Khách hàng: <strong>${order.customerName}</strong> (${order.customerPhone})
        </p>
    </div>
    <a class="btn btn-outline" href="${pageContext.request.contextPath}/mechanic/orders"><svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M19 12H5M11 18l-6-6 6-6"/></svg> Danh sách công việc</a>
</div>

<div class="stepper">
    <div class="step-item ${order.status == 'RECEIVED' ? 'current' : 'done'}">1. Tiếp nhận</div>
    <div class="step-item ${order.status == 'DIAGNOSING' ? 'current' : (order.status == 'REPAIRING' || order.status == 'COMPLETED' || order.status == 'PAID' ? 'done' : '')}">2. Kiểm tra</div>
    <div class="step-item ${order.status == 'REPAIRING' ? 'current' : (order.status == 'COMPLETED' || order.status == 'PAID' ? 'done' : '')}">3. Đang sửa chữa</div>
    <div class="step-item ${order.status == 'COMPLETED' ? 'current' : (order.status == 'PAID' ? 'done' : '')}">4. Hoàn thành</div>
    <div class="step-item ${order.status == 'PAID' ? 'done' : ''}">5. Đã thanh toán</div>
</div>

<div class="card">
    <div class="card-title">
        <span>Cập nhật Chẩn đoán &amp; Trạng thái sửa chữa</span>
        <span class="badge badge-${order.status}">${order.statusLabel}</span>
    </div>
    <form method="post" action="${pageContext.request.contextPath}/mechanic/order-detail">
        <input type="hidden" name="orderId" value="${order.id}">
        <input type="hidden" name="action" value="updateProgress">
        <div class="form-group">
            <label>Kết quả kiểm tra &amp; chẩn đoán kỹ thuật</label>
            <textarea class="form-control" name="diagnosis" ${order.status == 'PAID' ? 'readonly' : ''}>${order.diagnosis}</textarea>
        </div>
        <div class="form-grid">
            <div class="form-group">
                <label>Cập nhật trạng thái</label>
                <select class="form-control" name="status" ${order.status == 'PAID' ? 'disabled' : ''}>
                    <option value="RECEIVED" ${order.status == 'RECEIVED' ? 'selected' : ''}>RECEIVED — Đã tiếp nhận</option>
                    <option value="DIAGNOSING" ${order.status == 'DIAGNOSING' ? 'selected' : ''}>DIAGNOSING — Đang kiểm tra / chẩn đoán</option>
                    <option value="REPAIRING" ${order.status == 'REPAIRING' ? 'selected' : ''}>REPAIRING — Đang sửa chữa</option>
                    <option value="COMPLETED" ${order.status == 'COMPLETED' ? 'selected' : ''}>COMPLETED — Hoàn thành sửa (Chờ thanh toán)</option>
                </select>
            </div>
        </div>
        <c:if test="${order.status != 'PAID'}">
            <button type="submit" class="btn btn-primary">Lưu cập nhật tiến độ</button>
        </c:if>
    </form>
</div>

<div class="grid-2">
    <div class="card">
        <div class="card-title">Hạng mục Dịch vụ thực hiện</div>
        <c:if test="${order.status != 'PAID'}">
            <form method="post" action="${pageContext.request.contextPath}/mechanic/order-detail" class="inline-form" style="margin-bottom:16px;width:100%;">
                <input type="hidden" name="orderId" value="${order.id}">
                <input type="hidden" name="action" value="addService">
                <select class="form-control" name="serviceId" style="flex:1;min-width:190px;" required>
                    <c:forEach var="s" items="${allServices}">
                        <option value="${s.id}">${s.serviceCode} - ${s.name} (<fmt:formatNumber value="${s.price}" type="number" groupingUsed="true"/> đ)</option>
                    </c:forEach>
                </select>
                <input class="form-control" type="number" name="quantity" value="1" min="1" style="width:72px;">
                <button type="submit" class="btn btn-sm btn-primary">+ Thêm</button>
            </form>
        </c:if>
        <table>
            <thead>
                <tr><th>Dịch vụ</th><th class="text-center">SL</th><th class="text-right">Thành tiền</th><th></th></tr>
            </thead>
            <tbody>
                <c:forEach var="s" items="${order.services}">
                    <tr>
                        <td>${s.serviceName}</td>
                        <td class="text-center">${s.quantity}</td>
                        <td class="text-right"><fmt:formatNumber value="${s.subtotal}" type="number" groupingUsed="true"/> đ</td>
                        <td class="text-right">
                            <c:if test="${order.status != 'PAID'}">
                                <form method="post" action="${pageContext.request.contextPath}/mechanic/order-detail">
                                    <input type="hidden" name="orderId" value="${order.id}">
                                    <input type="hidden" name="action" value="removeService">
                                    <input type="hidden" name="itemId" value="${s.id}">
                                    <button type="submit" class="btn btn-sm btn-outline" style="color:#dc2626;border-color:#fecaca;">&times;</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>

    <div class="card">
        <div class="card-title">Phụ tùng xuất kho thay thế</div>
        <c:if test="${order.status != 'PAID'}">
            <form method="post" action="${pageContext.request.contextPath}/mechanic/order-detail" class="inline-form" style="margin-bottom:16px;width:100%;">
                <input type="hidden" name="orderId" value="${order.id}">
                <input type="hidden" name="action" value="addPart">
                <select class="form-control" name="partId" style="flex:1;min-width:190px;" required>
                    <c:forEach var="p" items="${allParts}">
                        <option value="${p.id}">
                            ${p.partCode} - ${p.name} (Tồn: ${p.stockQuantity} ${p.unit} | <fmt:formatNumber value="${p.unitPrice}" type="number" groupingUsed="true"/> đ)
                        </option>
                    </c:forEach>
                </select>
                <input class="form-control" type="number" name="quantity" value="1" min="1" style="width:72px;">
                <button type="submit" class="btn btn-sm btn-primary">+ Xuất kho</button>
            </form>
        </c:if>
        <table>
            <thead>
                <tr><th>Phụ tùng</th><th class="text-center">SL</th><th class="text-right">Thành tiền</th><th></th></tr>
            </thead>
            <tbody>
                <c:forEach var="p" items="${order.parts}">
                    <tr>
                        <td>${p.partName}</td>
                        <td class="text-center">${p.quantity} ${p.unit}</td>
                        <td class="text-right"><fmt:formatNumber value="${p.subtotal}" type="number" groupingUsed="true"/> đ</td>
                        <td class="text-right">
                            <c:if test="${order.status != 'PAID'}">
                                <form method="post" action="${pageContext.request.contextPath}/mechanic/order-detail">
                                    <input type="hidden" name="orderId" value="${order.id}">
                                    <input type="hidden" name="action" value="removePart">
                                    <input type="hidden" name="itemId" value="${p.id}">
                                    <button type="submit" class="btn btn-sm btn-outline" style="color:#dc2626;border-color:#fecaca;">&times;</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<c:set var="approvalAction" value="/mechanic/order-detail" scope="request"/>
<jsp:include page="/WEB-INF/views/common/approval-staff.jsp"/>

<c:choose>
    <c:when test="${order.status == 'PAID'}">
        <jsp:include page="/WEB-INF/views/common/inspection-view.jsp"/>
    </c:when>
    <c:otherwise>
        <div class="card">
            <div class="card-title">Phiếu sức khỏe xe</div>
            <form method="post" action="${pageContext.request.contextPath}/mechanic/order-detail">
                <input type="hidden" name="orderId" value="${order.id}">
                <input type="hidden" name="action" value="saveInspection">
                <c:forEach var="it" items="${inspection}" varStatus="vs">
                    <div class="inspect-row">
                        <strong><c:out value="${it.itemName}"/></strong>
                        <div class="inspect-opts">
                            <label class="io-GOOD"><input type="radio" name="inspect_status_${vs.index}" value="GOOD" ${it.status == 'GOOD' ? 'checked' : ''}><span>Tốt</span></label>
                            <label class="io-WARNING"><input type="radio" name="inspect_status_${vs.index}" value="WARNING" ${it.status == 'WARNING' ? 'checked' : ''}><span>Lưu ý</span></label>
                            <label class="io-CRITICAL"><input type="radio" name="inspect_status_${vs.index}" value="CRITICAL" ${it.status == 'CRITICAL' ? 'checked' : ''}><span>Thay ngay</span></label>
                        </div>
                        <input class="form-control" name="inspect_note_${vs.index}" maxlength="255" placeholder="Ghi chú" aria-label="Ghi chú" value="<c:out value='${it.note}'/>">
                    </div>
                </c:forEach>
                <button type="submit" class="btn btn-primary" style="margin-top:14px;">Lưu phiếu sức khỏe</button>
            </form>
        </div>
    </c:otherwise>
</c:choose>

<div class="card" style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:14px;">
    <div>
        <span style="color:#5a6a63;">Tiền công dịch vụ:</span> <strong><fmt:formatNumber value="${order.totalServiceCost}" type="number" groupingUsed="true"/> đ</strong>
        &nbsp;|&nbsp;
        <span style="color:#5a6a63;">Tiền phụ tùng:</span> <strong><fmt:formatNumber value="${order.totalPartCost}" type="number" groupingUsed="true"/> đ</strong>
    </div>
    <div style="font-size:1.35rem;color:#0b6b50;font-weight:800;">
        Tổng cộng: <fmt:formatNumber value="${order.totalAmount}" type="number" groupingUsed="true"/> đ
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
