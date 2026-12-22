<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Chi tiết Phiếu ${order.orderCode}" scope="request"/>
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
    <div class="inline-form">
        <c:if test="${not empty invoice}">
            <a class="btn btn-success" href="${pageContext.request.contextPath}/admin/invoice-print?id=${invoice.id}">Xem / In Hóa đơn</a>
        </c:if>
        <a class="btn btn-outline" href="${pageContext.request.contextPath}/admin/orders"><svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M19 12H5M11 18l-6-6 6-6"/></svg> Danh sách phiếu</a>
    </div>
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
        <span>Phân công Kỹ thuật viên, Chẩn đoán &amp; Trạng thái</span>
        <span class="badge badge-${order.status}">${order.statusLabel}</span>
    </div>
    <form method="post" action="${pageContext.request.contextPath}/admin/order-detail">
        <input type="hidden" name="orderId" value="${order.id}">
        <input type="hidden" name="action" value="updateProgress">
        <div class="form-grid">
            <div class="form-group">
                <label>Kỹ thuật viên phụ trách</label>
                <select class="form-control" name="mechanicId" ${order.status == 'PAID' ? 'disabled' : ''}>
                    <option value="">-- Chưa phân công --</option>
                    <c:forEach var="m" items="${mechanics}">
                        <option value="${m.id}" ${order.mechanicId == m.id ? 'selected' : ''}>${m.fullName}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label>Trạng thái phiếu</label>
                <select class="form-control" name="status" ${order.status == 'PAID' ? 'disabled' : ''}>
                    <option value="RECEIVED" ${order.status == 'RECEIVED' ? 'selected' : ''}>RECEIVED — Đã tiếp nhận</option>
                    <option value="DIAGNOSING" ${order.status == 'DIAGNOSING' ? 'selected' : ''}>DIAGNOSING — Đang kiểm tra</option>
                    <option value="REPAIRING" ${order.status == 'REPAIRING' ? 'selected' : ''}>REPAIRING — Đang sửa chữa</option>
                    <option value="COMPLETED" ${order.status == 'COMPLETED' ? 'selected' : ''}>COMPLETED — Hoàn thành sửa chữa</option>
                </select>
            </div>
        </div>
        <div class="form-group">
            <label>Kết quả chẩn đoán &amp; ghi chú sửa chữa</label>
            <textarea class="form-control" name="diagnosis" ${order.status == 'PAID' ? 'readonly' : ''}>${order.diagnosis}</textarea>
        </div>
        <c:if test="${order.status != 'PAID'}">
            <button type="submit" class="btn btn-primary">Lưu thay đổi</button>
        </c:if>
    </form>
</div>

<div class="grid-2">
    <div class="card">
        <div class="card-title">Dịch vụ thực hiện</div>
        <c:if test="${order.status != 'PAID'}">
            <form method="post" action="${pageContext.request.contextPath}/admin/order-detail" class="inline-form" style="margin-bottom:16px;width:100%;">
                <input type="hidden" name="orderId" value="${order.id}">
                <input type="hidden" name="action" value="addService">
                <select class="form-control" name="serviceId" style="flex:1;min-width:180px;" required>
                    <c:forEach var="s" items="${allServices}">
                        <option value="${s.id}">${s.serviceCode} - ${s.name} (<fmt:formatNumber value="${s.price}" type="number" groupingUsed="true"/> đ)</option>
                    </c:forEach>
                </select>
                <input class="form-control" type="number" name="quantity" value="1" min="1" style="width:68px;">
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
                                <form method="post" action="${pageContext.request.contextPath}/admin/order-detail">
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
        <div class="card-title">Phụ tùng xuất kho</div>
        <c:if test="${order.status != 'PAID'}">
            <form method="post" action="${pageContext.request.contextPath}/admin/order-detail" class="inline-form" style="margin-bottom:16px;width:100%;">
                <input type="hidden" name="orderId" value="${order.id}">
                <input type="hidden" name="action" value="addPart">
                <select class="form-control" name="partId" style="flex:1;min-width:180px;" required>
                    <c:forEach var="p" items="${allParts}">
                        <option value="${p.id}">${p.partCode} - ${p.name} (Tồn: ${p.stockQuantity} | <fmt:formatNumber value="${p.unitPrice}" type="number" groupingUsed="true"/> đ)</option>
                    </c:forEach>
                </select>
                <input class="form-control" type="number" name="quantity" value="1" min="1" style="width:68px;">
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
                                <form method="post" action="${pageContext.request.contextPath}/admin/order-detail">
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

<c:set var="approvalAction" value="/admin/order-detail" scope="request"/>
<jsp:include page="/WEB-INF/views/common/approval-staff.jsp"/>
<jsp:include page="/WEB-INF/views/common/inspection-view.jsp"/>

<div class="card">
    <div class="card-title">Mã QR tra cứu tiến độ</div>
    <div class="qr-pay-panel">
            <img src="${trackQrUrl}" alt="Mã QR theo dõi tiến độ" width="130" height="130" loading="lazy">
            <div>
                <div class="qr-pay-title">Quét để theo dõi tiến độ sửa xe</div>
                <div class="qr-pay-line">Không cần đăng nhập, chỉ người có mã này xem được.</div>
                <a class="btn btn-sm btn-outline" style="margin-top:8px;" target="_blank" href="<c:out value='${trackUrl}'/>">Mở trang theo dõi</a>
            </div>
        </div>
    <c:if test="${not empty review}">
        <div class="review-box"><span class="stars">${review.stars}</span> <c:out value="${review.comment}"/></div>
    </c:if>
</div>

<div class="card">
    <div class="card-title">Tổng kết Chi phí &amp; Xuất Hóa đơn Thanh toán</div>
    <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;background:#f6f9f7;padding:16px 20px;border-radius:12px;margin-bottom:18px;border:1px solid #dde5e1;">
        <div>
            <div>Tiền công dịch vụ: <strong><fmt:formatNumber value="${order.totalServiceCost}" type="number" groupingUsed="true"/> đ</strong></div>
            <div>Tiền phụ tùng thay thế: <strong><fmt:formatNumber value="${order.totalPartCost}" type="number" groupingUsed="true"/> đ</strong></div>
        </div>
        <div style="font-size:1.5rem;font-weight:800;color:#0b6b50;">
            Tổng cộng: <fmt:formatNumber value="${order.totalAmount}" type="number" groupingUsed="true"/> đ
        </div>
    </div>

    <c:choose>
        <c:when test="${order.status == 'PAID' && not empty invoice}">
            <div class="alert alert-success" style="margin-bottom:0;">
                <span>
                    &#10004; Đã thanh toán theo hóa đơn <strong>${invoice.invoiceCode}</strong>
                    (Thực thu: <strong><fmt:formatNumber value="${invoice.totalAmount}" type="number" groupingUsed="true"/> đ</strong>).
                </span>
                <a class="btn btn-sm btn-success" href="${pageContext.request.contextPath}/admin/invoice-print?id=${invoice.id}">Xem &amp; In hóa đơn <svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg></a>
            </div>
        </c:when>
        <c:otherwise>
            <form method="post" action="${pageContext.request.contextPath}/admin/invoices"
                  onsubmit="return confirm('Xác nhận thanh toán và xuất hóa đơn cho phiếu ${order.orderCode}?');">
                <input type="hidden" name="orderId" value="${order.id}">
                <div class="form-grid">
                    <div class="form-group">
                        <label>Phương thức thanh toán</label>
                        <select class="form-control" name="paymentMethod">
                            <option value="CASH">Tiền mặt (CASH)</option>
                            <option value="BANK_TRANSFER">Chuyển khoản ngân hàng (BANK_TRANSFER)</option>
                            <option value="CARD">Quẹt thẻ (CARD)</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label>Giảm giá / Khuyến mãi (VNĐ)</label>
                        <input class="form-control" type="number" name="discount" value="0" min="0" step="10000">
                    </div>
                </div>
                <div class="qr-pay-panel" id="qrPayPanel"
                     data-qr-base="${qrBase}" data-total="${order.totalAmount}">
                    <img id="qrPayImg" src="${qrUrl}" alt="Mã VietQR chuyển khoản" width="170" height="170" loading="lazy">
                    <div>
                        <div class="qr-pay-title">Khách chuyển khoản? Quét mã VietQR</div>
                        <div class="qr-pay-line">Ngân hàng: <strong>${bankId}</strong> — STK: <strong>${bankAccountNo}</strong></div>
                        <div class="qr-pay-line">Chủ TK: <strong>${bankAccountName}</strong></div>
                        <div class="qr-pay-line">Nội dung: <strong>${order.orderCode}</strong></div>
                        <div class="qr-pay-amount">Số tiền: <span id="qrPayAmount"><fmt:formatNumber value="${order.totalAmount}" type="number" groupingUsed="true"/></span> đ</div>
                        <small style="color:#5a6a63;">Mã QR tự cập nhật theo số tiền giảm giá bạn nhập.</small>
                    </div>
                </div>
                <button type="submit" class="btn btn-success" style="padding:11px 22px;">
                    &#10004; Xác nhận Thanh toán &amp; Xuất Hóa đơn
                </button>
            </form>
            <script>
                (function () {
                    var panel = document.getElementById('qrPayPanel');
                    var discountInput = document.querySelector('input[name="discount"]');
                    if (!panel || !discountInput) return;
                    var total = Number(panel.dataset.total) || 0;
                    var timer;
                    discountInput.addEventListener('input', function () {
                        clearTimeout(timer);
                        timer = setTimeout(function () {
                            var pay = Math.max(0, total - (Number(discountInput.value) || 0));
                            document.getElementById('qrPayAmount').textContent = pay.toLocaleString('vi-VN');
                            document.getElementById('qrPayImg').src = panel.dataset.qrBase + '&amount=' + pay;
                        }, 400);
                    });
                })();
            </script>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
