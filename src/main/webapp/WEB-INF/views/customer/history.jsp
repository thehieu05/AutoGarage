<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Lịch sử sửa chữa" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>Lịch sử Sửa chữa &amp; Hóa đơn</h1>
        <p class="page-subtitle">Theo dõi trực tiếp tiến độ xe trong xưởng và chi tiết phụ tùng, hóa đơn đã thanh toán</p>
    </div>
</div>

<c:if test="${not empty selectedOrder}">
    <div class="card" style="border-color:#93c5fd;">
        <div class="card-title">
            <div>
                Chi tiết Phiếu: <span style="color:#2563eb;">${selectedOrder.orderCode}</span>
                &nbsp;—&nbsp;
                <span class="license-plate" style="font-size:0.85rem;padding:2px 8px;">${selectedOrder.licensePlate}</span>
            </div>
            <span class="badge badge-${selectedOrder.status}">${selectedOrder.statusLabel}</span>
        </div>

        <div class="stepper">
            <div class="step-item ${selectedOrder.status == 'RECEIVED' ? 'current' : 'done'}">1. Tiếp nhận</div>
            <div class="step-item ${selectedOrder.status == 'DIAGNOSING' ? 'current' : (selectedOrder.status == 'REPAIRING' || selectedOrder.status == 'COMPLETED' || selectedOrder.status == 'PAID' ? 'done' : '')}">2. Kiểm tra</div>
            <div class="step-item ${selectedOrder.status == 'REPAIRING' ? 'current' : (selectedOrder.status == 'COMPLETED' || selectedOrder.status == 'PAID' ? 'done' : '')}">3. Đang sửa chữa</div>
            <div class="step-item ${selectedOrder.status == 'COMPLETED' ? 'current' : (selectedOrder.status == 'PAID' ? 'done' : '')}">4. Hoàn thành</div>
            <div class="step-item ${selectedOrder.status == 'PAID' ? 'done' : ''}">5. Đã thanh toán</div>
        </div>

        <div style="background:#f8fafc;border:1px solid #e2e8f0;border-radius:10px;padding:14px 16px;margin-bottom:18px;">
            <strong style="font-size:0.84rem;color:#475569;text-transform:uppercase;">Kết quả chẩn đoán kỹ thuật:</strong>
            <div style="margin-top:4px;">${not empty selectedOrder.diagnosis ? selectedOrder.diagnosis : 'Đang cập nhật chẩn đoán...'}</div>
        </div>

        <div class="grid-2">
            <div>
                <h4 style="margin-bottom:10px;">Hạng mục Dịch vụ</h4>
                <table>
                    <thead>
                        <tr><th>Dịch vụ</th><th class="text-center">SL</th><th class="text-right">Thành tiền</th></tr>
                    </thead>
                    <tbody>
                        <c:forEach var="s" items="${selectedOrder.services}">
                            <tr>
                                <td>${s.serviceName}</td>
                                <td class="text-center">${s.quantity}</td>
                                <td class="text-right"><fmt:formatNumber value="${s.subtotal}" type="number" groupingUsed="true"/> đ</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
            <div>
                <h4 style="margin-bottom:10px;">Phụ tùng thay thế</h4>
                <table>
                    <thead>
                        <tr><th>Phụ tùng</th><th class="text-center">SL</th><th class="text-right">Thành tiền</th></tr>
                    </thead>
                    <tbody>
                        <c:forEach var="p" items="${selectedOrder.parts}">
                            <tr>
                                <td>${p.partName}</td>
                                <td class="text-center">${p.quantity} ${p.unit}</td>
                                <td class="text-right"><fmt:formatNumber value="${p.subtotal}" type="number" groupingUsed="true"/> đ</td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>

        <c:if test="${not empty selectedInvoice}">
            <div class="alert alert-success" style="margin-top:18px;margin-bottom:0;">
                <span>
                    &#10004; <strong>Hóa đơn ${selectedInvoice.invoiceCode}</strong> — Đã thanh toán
                    <strong><fmt:formatNumber value="${selectedInvoice.totalAmount}" type="number" groupingUsed="true"/> đ</strong>
                    (Giảm giá: <fmt:formatNumber value="${selectedInvoice.discount}" type="number" groupingUsed="true"/> đ •
                    ${selectedInvoice.paymentMethodLabel} •
                    <fmt:formatDate value="${selectedInvoice.paidAt}" pattern="dd/MM/yyyy HH:mm"/>)
                </span>
            </div>
        </c:if>
    </div>
</c:if>

<div class="card">
    <div class="card-title">Danh sách Phiếu sửa chữa (${orders.size()})</div>
    <c:choose>
        <c:when test="${empty orders}">
            <p class="page-subtitle">Chưa có phiếu sửa chữa nào cho các xe của bạn.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Mã phiếu</th>
                            <th>Phương tiện</th>
                            <th>Kỹ thuật viên</th>
                            <th>Ngày tiếp nhận</th>
                            <th>Trạng thái</th>
                            <th class="text-right">Tổng tiền</th>
                            <th class="text-right">Xem</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="o" items="${orders}">
                            <tr>
                                <td><strong>${o.orderCode}</strong></td>
                                <td>
                                    <span class="license-plate" style="font-size:0.84rem;padding:2px 8px;">${o.licensePlate}</span>
                                    <div style="font-size:0.8rem;color:#64748b;margin-top:3px;">${o.vehicleInfo}</div>
                                </td>
                                <td>${not empty o.mechanicName ? o.mechanicName : 'Chờ phân công'}</td>
                                <td><fmt:formatDate value="${o.receivedAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                                <td><span class="badge badge-${o.status}">${o.statusLabel}</span></td>
                                <td class="text-right">
                                    <strong><fmt:formatNumber value="${o.totalAmount}" type="number" groupingUsed="true"/> đ</strong>
                                </td>
                                <td class="text-right">
                                    <a class="btn btn-sm btn-primary"
                                       href="${pageContext.request.contextPath}/customer/history?orderId=${o.id}">Chi tiết</a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
