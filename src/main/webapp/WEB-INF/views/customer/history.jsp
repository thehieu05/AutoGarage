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

<c:if test="${pendingApprovals > 0}">
    <div class="alert alert-warning"><span>&#9888; Bạn có <strong>${pendingApprovals}</strong> hạng mục phát sinh đang chờ duyệt. Mở phiếu để đồng ý hoặc từ chối.</span></div>
</c:if>

<c:if test="${not empty selectedOrder}">
    <div class="card" style="border-color:#8fd9c0;">
        <div class="card-title">
            <div>
                Chi tiết Phiếu: <span style="color:#0b6b50;">${selectedOrder.orderCode}</span>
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

        <div style="background:#f6f9f7;border:1px solid #dde5e1;border-radius:10px;padding:14px 16px;margin-bottom:18px;">
            <strong style="font-size:0.84rem;color:#465750;text-transform:uppercase;">Kết quả chẩn đoán kỹ thuật:</strong>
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

        <div class="order-total">Tổng cộng: <strong><fmt:formatNumber value="${selectedOrder.totalAmount}" type="number"/> đ</strong></div>

        <c:if test="${selectedOrder.status == 'COMPLETED'}">
            <div class="qr-pay-panel" id="thanh-toan">
                <img src="${qrUrl}" alt="Mã VietQR thanh toán" width="190" height="190">
                <div>
                    <div class="qr-pay-title">Xe đã sửa xong — thanh toán chuyển khoản</div>
                    <div class="qr-pay-line">Ngân hàng: <strong>${bankId}</strong> — STK: <strong>${bankAccountNo}</strong></div>
                    <div class="qr-pay-line">Chủ TK: <strong>${bankAccountName}</strong></div>
                    <div class="qr-pay-line">Nội dung: <strong>${selectedOrder.orderCode}</strong></div>
                    <div class="qr-pay-amount"><fmt:formatNumber value="${selectedOrder.totalAmount}" type="number"/> đ</div>
                    <small style="color:#5a6a63;">Gara kiểm tra tiền về rồi xác nhận và xuất hóa đơn. Bạn cũng có thể trả tiền mặt hoặc quẹt thẻ tại quầy.</small>
                </div>
            </div>
        </c:if>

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

    <c:if test="${not empty approvals}">
        <div class="card">
            <div class="card-title">Hạng mục phát sinh cần bạn duyệt</div>
            <c:forEach var="ap" items="${approvals}">
                <div class="approval-item">
                    <div>
                        <strong><c:out value="${ap.title}"/></strong> — dự kiến <strong><fmt:formatNumber value="${ap.estimatedCost}" type="number"/> đ</strong>
                        <c:if test="${not empty ap.reason}"><div class="health-note">Lý do: <c:out value="${ap.reason}"/></div></c:if>
                        <div class="health-note">Người đề xuất: <c:out value="${ap.createdByName}"/></div>
                    </div>
                    <c:choose>
                        <c:when test="${ap.pending && selectedOrder.status != 'PAID'}">
                            <form method="post" action="${pageContext.request.contextPath}/customer/history" class="inline-form">
                                <input type="hidden" name="orderId" value="${selectedOrder.id}">
                                <input type="hidden" name="approvalId" value="${ap.id}">
                                <input class="form-control" name="note" maxlength="255" placeholder="Lời nhắn (nếu có)" aria-label="Lời nhắn">
                                <button class="btn btn-sm btn-success" name="action" value="approve">Đồng ý</button>
                                <button class="btn btn-sm btn-outline" name="action" value="reject" style="color:#dc2626;border-color:#fecaca;">Từ chối</button>
                            </form>
                        </c:when>
                        <c:otherwise><span class="badge ${ap.badgeClass}">${ap.statusLabel}</span></c:otherwise>
                    </c:choose>
                </div>
            </c:forEach>
        </div>
    </c:if>

    <jsp:include page="/WEB-INF/views/common/inspection-view.jsp"/>

    <c:if test="${selectedOrder.status == 'PAID'}">
        <div class="card">
            <div class="card-title">Đánh giá dịch vụ</div>
            <c:choose>
                <c:when test="${not empty review}">
                    <div class="review-box"><span class="stars">${review.stars}</span> <c:out value="${review.comment}"/></div>
                </c:when>
                <c:otherwise>
                    <form method="post" action="${pageContext.request.contextPath}/customer/history">
                        <input type="hidden" name="action" value="review">
                        <input type="hidden" name="orderId" value="${selectedOrder.id}">
                        <div class="star-input">
                            <c:forEach var="i" begin="1" end="5">
                                <input type="radio" id="star${6 - i}" name="rating" value="${6 - i}" required><label for="star${6 - i}" title="${6 - i} sao">&#9733;</label>
                            </c:forEach>
                        </div>
                        <div class="form-group">
                            <textarea class="form-control" name="comment" maxlength="1000" placeholder="Bạn thấy dịch vụ và kỹ thuật viên thế nào?" aria-label="Nhận xét"></textarea>
                        </div>
                        <button type="submit" class="btn btn-primary">Gửi đánh giá</button>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <div class="card">
        <div class="card-title">Mã QR theo dõi tiến độ</div>
        <div class="qr-pay-panel">
            <img src="${trackQrUrl}" alt="Mã QR theo dõi tiến độ" width="130" height="130" loading="lazy">
            <div>
                <div class="qr-pay-title">Quét để theo dõi tiến độ sửa xe</div>
                <div class="qr-pay-line">Không cần đăng nhập, chỉ người có mã này xem được.</div>
                <a class="btn btn-sm btn-outline" style="margin-top:8px;" target="_blank" href="<c:out value='${trackUrl}'/>">Mở trang theo dõi</a>
            </div>
        </div>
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
                                    <div style="font-size:0.8rem;color:#5a6a63;margin-top:3px;">${o.vehicleInfo}</div>
                                </td>
                                <td>${not empty o.mechanicName ? o.mechanicName : 'Chờ phân công'}</td>
                                <td><fmt:formatDate value="${o.receivedAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                                <td><span class="badge badge-${o.status}">${o.statusLabel}</span></td>
                                <td class="text-right">
                                    <strong><fmt:formatNumber value="${o.totalAmount}" type="number" groupingUsed="true"/> đ</strong>
                                </td>
                                <td class="text-right">
                                    <a class="btn btn-sm btn-primary"
                                       href="${pageContext.request.contextPath}/customer/history?orderId=${o.id}">${o.status == 'COMPLETED' ? 'Thanh toán' : 'Chi tiết'}</a>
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
