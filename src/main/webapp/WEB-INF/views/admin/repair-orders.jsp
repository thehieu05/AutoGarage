<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Quản lý Phiếu sửa chữa" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>Quản lý Phiếu sửa chữa (Repair Orders)</h1>
        <p class="page-subtitle">Điều phối xe trong xưởng hoặc lập phiếu tiếp nhận nhanh cho khách vãng lai</p>
    </div>
    <form class="search-box search-form" method="get" action="${pageContext.request.contextPath}/admin/orders">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
        <input type="hidden" name="status" value="${statusFilter}">
        <input class="form-control" type="search" name="q" value="<c:out value='${q}'/>" placeholder="Tìm mã phiếu, khách, SĐT, biển số, KTV...">
        <button type="submit" class="btn btn-primary btn-sm">Tìm</button>
        <c:if test="${not empty q}"><a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/admin/orders?status=${statusFilter}">Xóa lọc</a></c:if>
    </form>
</div>

<div class="card">
    <div class="card-title">Tiếp nhận xe trực tiếp tại xưởng (Khách vãng lai)</div>
    <form method="post" action="${pageContext.request.contextPath}/admin/orders">
        <input type="hidden" name="action" value="createWalkIn">
        <div class="form-grid">
            <div class="form-group">
                <label>Chọn xe trong hệ thống *</label>
                <select class="form-control" name="vehicleId" required>
                    <c:forEach var="v" items="${vehicles}">
                        <option value="${v.id}">${v.licensePlate} — ${v.brand} ${v.model} (Chủ xe: ${v.customerName})</option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label>Phân công Kỹ thuật viên</label>
                <select class="form-control" name="mechanicId">
                    <option value="">-- Chưa phân công --</option>
                    <c:forEach var="m" items="${mechanics}">
                        <option value="${m.id}">${m.fullName}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label>Tình trạng tiếp nhận ban đầu</label>
                <input class="form-control" type="text" name="diagnosis" placeholder="VD: Khách vào kiểm tra gầm, thay dầu động cơ...">
            </div>
        </div>
        <button type="submit" class="btn btn-primary">+ Lập phiếu sửa chữa mới</button>
    </form>
</div>

<div class="filter-tabs">
    <a class="filter-tab ${statusFilter == 'ALL' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/orders?status=ALL&q=${qParam}">Tất cả</a>
    <a class="filter-tab ${statusFilter == 'RECEIVED' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/orders?status=RECEIVED&q=${qParam}">Tiếp nhận</a>
    <a class="filter-tab ${statusFilter == 'DIAGNOSING' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/orders?status=DIAGNOSING&q=${qParam}">Kiểm tra</a>
    <a class="filter-tab ${statusFilter == 'REPAIRING' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/orders?status=REPAIRING&q=${qParam}">Đang sửa</a>
    <a class="filter-tab ${statusFilter == 'COMPLETED' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/orders?status=COMPLETED&q=${qParam}">Chờ thanh toán</a>
    <a class="filter-tab ${statusFilter == 'PAID' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/orders?status=PAID&q=${qParam}">Đã thanh toán</a>
</div>

<div class="card">
    <div class="table-wrap">
        <table id="adminOrdersTable">
            <thead>
                <tr>
                    <th>Mã phiếu</th>
                    <th>Khách hàng</th>
                    <th>Phương tiện</th>
                    <th>Kỹ thuật viên</th>
                    <th>Tiếp nhận</th>
                    <th>Trạng thái</th>
                    <th class="text-right">Tổng tiền</th>
                    <th class="text-right">Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="o" items="${orders}">
                    <tr>
                        <td><strong>${o.orderCode}</strong></td>
                        <td><strong>${o.customerName}</strong><br><small style="color:#5a6a63;">${o.customerPhone}</small></td>
                        <td>
                            <span class="license-plate" style="font-size:0.82rem;padding:2px 7px;">${o.licensePlate}</span>
                            <div style="font-size:0.8rem;color:#5a6a63;margin-top:3px;">${o.vehicleInfo}</div>
                        </td>
                        <td>${not empty o.mechanicName ? o.mechanicName : '-'}</td>
                        <td><fmt:formatDate value="${o.receivedAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                        <td><span class="badge badge-${o.status}">${o.statusLabel}</span></td>
                        <td class="text-right"><strong><fmt:formatNumber value="${o.totalAmount}" type="number" groupingUsed="true"/> đ</strong></td>
                        <td class="text-right">
                            <a class="btn btn-sm btn-primary"
                               href="${pageContext.request.contextPath}/admin/order-detail?id=${o.id}">Xử lý / Thanh toán</a>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
    <%@ include file="/WEB-INF/views/common/pagination.jsp" %>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
