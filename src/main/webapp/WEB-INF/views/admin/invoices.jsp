<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Quản lý Hóa đơn & Doanh thu" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>Quản lý Hóa đơn &amp; Báo cáo Doanh thu</h1>
        <p class="page-subtitle">Tra cứu toàn bộ hóa đơn đã thanh toán và in lại phiếu giao khách hàng</p>
    </div>
    <form class="search-box search-form" method="get" action="${pageContext.request.contextPath}/admin/invoices">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
        <input class="form-control" type="search" name="q" value="<c:out value='${q}'/>" placeholder="Tìm mã HĐ, mã phiếu, khách, SĐT, biển số...">
        <button type="submit" class="btn btn-primary btn-sm">Tìm</button>
        <c:if test="${not empty q}"><a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/admin/invoices">Xóa lọc</a></c:if>
    </form>
</div>

<div class="stats-grid">
    <div class="stat-card success">
        <div>
            <div class="stat-label">Doanh thu tháng hiện tại</div>
            <div class="stat-value" style="font-size:1.4rem;">
                <fmt:formatNumber value="${stats.monthlyRevenue}" type="number" groupingUsed="true"/> đ
            </div>
        </div>
        <div class="stat-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="23 6 13.5 15.5 8.5 10.5 1 18"/><polyline points="17 6 23 6 23 12"/>
            </svg>
        </div>
    </div>
    <div class="stat-card">
        <div>
            <div class="stat-label">Tổng doanh thu tích lũy</div>
            <div class="stat-value" style="font-size:1.4rem;">
                <fmt:formatNumber value="${stats.totalRevenue}" type="number" groupingUsed="true"/> đ
            </div>
        </div>
        <div class="stat-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="12" y1="1" x2="12" y2="23"/><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"/>
            </svg>
        </div>
    </div>
    <div class="stat-card warning">
        <div>
            <div class="stat-label">Số hóa đơn đã xuất</div>
            <div class="stat-value">${invoiceCount}</div>
        </div>
        <div class="stat-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/>
            </svg>
        </div>
    </div>
</div>

<div class="card">
    <div class="card-title" style="display:flex;justify-content:space-between;align-items:center;gap:12px;flex-wrap:wrap;">
        <span>Danh sách hóa đơn<c:if test="${not empty q}"> — kết quả cho "<c:out value="${q}"/>"</c:if></span>
        <a class="btn btn-sm btn-success" href="${pageContext.request.contextPath}/admin/invoice-export?q=${qParam}">
            &#128190; Xuất Excel (${totalItems} hóa đơn)
        </a>
    </div>
    <div class="table-wrap">
        <table id="invoicesTable">
            <thead>
                <tr>
                    <th>Mã hóa đơn</th>
                    <th>Mã phiếu</th>
                    <th>Khách hàng / Biển số</th>
                    <th>Phương thức</th>
                    <th class="text-right">Giảm giá</th>
                    <th class="text-right">Thực thu</th>
                    <th>Thời gian</th>
                    <th class="text-right">In</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="inv" items="${invoices}">
                    <tr>
                        <td><strong>${inv.invoiceCode}</strong></td>
                        <td>${inv.orderCode}</td>
                        <td>
                            <strong>${inv.customerName}</strong><br>
                            <span class="license-plate" style="font-size:0.78rem;padding:1px 6px;margin-top:3px;">${inv.licensePlate}</span>
                            <small style="color:#5a6a63;"> ${inv.vehicleInfo}</small>
                        </td>
                        <td><span class="badge badge-CONFIRMED">${inv.paymentMethodLabel}</span></td>
                        <td class="text-right"><fmt:formatNumber value="${inv.discount}" type="number" groupingUsed="true"/> đ</td>
                        <td class="text-right"><strong style="color:#059669;"><fmt:formatNumber value="${inv.totalAmount}" type="number" groupingUsed="true"/> đ</strong></td>
                        <td><fmt:formatDate value="${inv.paidAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                        <td class="text-right">
                            <a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/admin/invoice-print?id=${inv.id}">Xem / In</a>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
    <%@ include file="/WEB-INF/views/common/pagination.jsp" %>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
