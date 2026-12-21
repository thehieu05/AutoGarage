<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Phiếu sửa chữa được phân công" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>Bảng công việc Kỹ thuật viên</h1>
        <p class="page-subtitle">Cập nhật kết quả kiểm tra, tiến độ sửa chữa và xuất kho phụ tùng cho từng xe</p>
    </div>
    <div class="search-box">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
        <input class="form-control" type="text" data-table-search="mechanicOrdersTable" placeholder="Tìm theo biển số, mã phiếu, khách hàng...">
    </div>
</div>

<div class="card">
    <c:choose>
        <c:when test="${empty orders}">
            <p class="page-subtitle">Hiện chưa có phiếu sửa chữa nào được phân công cho bạn.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table id="mechanicOrdersTable">
                    <thead>
                        <tr>
                            <th>Mã phiếu</th>
                            <th>Phương tiện</th>
                            <th>Khách hàng</th>
                            <th>Chẩn đoán hiện tại</th>
                            <th>Trạng thái</th>
                            <th class="text-right">Thao tác</th>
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
                                <td><strong>${o.customerName}</strong><br><small style="color:#64748b;">${o.customerPhone}</small></td>
                                <td style="max-width:300px;font-size:0.86rem;">${o.diagnosis}</td>
                                <td><span class="badge badge-${o.status}">${o.statusLabel}</span></td>
                                <td class="text-right">
                                    <a class="btn btn-sm btn-primary"
                                       href="${pageContext.request.contextPath}/mechanic/order-detail?id=${o.id}">Xử lý phiếu <svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg></a>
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
