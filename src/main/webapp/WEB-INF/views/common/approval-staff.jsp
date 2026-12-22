<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%-- De xuat phat sinh (KTV / Admin). Can: order, approvals, approvalAction (duong dan POST) --%>
<div class="card">
    <div class="card-title">Đề xuất hạng mục phát sinh (khách duyệt online)</div>
    <c:if test="${order.status != 'PAID'}">
        <form method="post" action="${pageContext.request.contextPath}${approvalAction}">
            <input type="hidden" name="orderId" value="${order.id}">
            <input type="hidden" name="action" value="proposeExtra">
            <div class="form-grid">
                <div class="form-group">
                    <label>Hạng mục phát sinh *</label>
                    <input class="form-control" name="title" maxlength="200" required placeholder="VD: Thay má phanh trước">
                </div>
                <div class="form-group">
                    <label>Chi phí dự kiến (đ) *</label>
                    <input class="form-control" type="number" name="estimatedCost" min="0" max="999999999" step="1000" required>
                </div>
            </div>
            <div class="form-group">
                <label>Lý do</label>
                <input class="form-control" name="reason" maxlength="500" placeholder="VD: Má phanh mòn 80%, không an toàn">
            </div>
            <button type="submit" class="btn btn-primary">Gửi khách duyệt</button>
        </form>
    </c:if>
    <c:forEach var="ap" items="${approvals}">
        <div class="approval-item">
            <div>
                <strong><c:out value="${ap.title}"/></strong> — <fmt:formatNumber value="${ap.estimatedCost}" type="number"/> đ
                <c:if test="${not empty ap.reason}"><div class="health-note"><c:out value="${ap.reason}"/></div></c:if>
                <c:if test="${not empty ap.customerNote}"><div class="health-note">Khách nhắn: <c:out value="${ap.customerNote}"/></div></c:if>
            </div>
            <span class="badge ${ap.badgeClass}">${ap.statusLabel}</span>
        </div>
    </c:forEach>
    <p class="page-subtitle" style="margin-top:12px;font-size:0.84rem;">Khi khách đồng ý, hãy thêm dịch vụ / phụ tùng tương ứng ở phần trên để tính vào tổng tiền.</p>
</div>
