<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Quản lý Lịch hẹn" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>Quản lý Lịch hẹn Sửa chữa</h1>
        <p class="page-subtitle">Duyệt lịch khách đặt trực tuyến, phân công kỹ thuật viên và tiếp nhận xe vào xưởng</p>
    </div>
    <div class="search-box">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
        <input class="form-control" type="text" data-table-search="appointmentsTable" placeholder="Tìm mã lịch hẹn, biển số, SĐT...">
    </div>
</div>

<div class="filter-tabs">
    <a class="filter-tab ${statusFilter == 'ALL' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/appointments?status=ALL">Tất cả</a>
    <a class="filter-tab ${statusFilter == 'PENDING' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/appointments?status=PENDING">Chờ duyệt</a>
    <a class="filter-tab ${statusFilter == 'CONFIRMED' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/appointments?status=CONFIRMED">Đã xác nhận</a>
    <a class="filter-tab ${statusFilter == 'IN_PROGRESS' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/appointments?status=IN_PROGRESS">Đang sửa</a>
    <a class="filter-tab ${statusFilter == 'COMPLETED' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/appointments?status=COMPLETED">Hoàn thành</a>
    <a class="filter-tab ${statusFilter == 'CANCELLED' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/appointments?status=CANCELLED">Đã hủy</a>
</div>

<div class="card">
    <div class="table-wrap">
        <table id="appointmentsTable">
            <thead>
                <tr>
                    <th>Mã lịch hẹn</th>
                    <th>Khách hàng</th>
                    <th>Phương tiện</th>
                    <th>Ngày / Giờ</th>
                    <th>Dịch vụ yêu cầu</th>
                    <th>Trạng thái</th>
                    <th>Xử lý</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="a" items="${appointments}">
                    <tr>
                        <td><strong>${a.appointmentCode}</strong></td>
                        <td><strong>${a.customerName}</strong><br><small style="color:#64748b;">${a.customerPhone}</small></td>
                        <td>
                            <span class="license-plate" style="font-size:0.82rem;padding:2px 7px;">${a.licensePlate}</span>
                            <div style="font-size:0.8rem;color:#64748b;margin-top:3px;">${a.vehicleInfo}</div>
                        </td>
                        <td>
                            <strong><fmt:formatDate value="${a.appointmentDate}" pattern="dd/MM/yyyy"/></strong><br>
                            <span class="spec-pill" style="margin-top:3px;display:inline-block;">${a.timeSlot}</span>
                        </td>
                        <td>
                            <c:forEach var="srv" items="${a.services}">
                                <div style="font-size:0.85rem;">&#8226; ${srv.name}</div>
                            </c:forEach>
                            <c:if test="${not empty a.notes}">
                                <small style="color:#64748b;">Ghi chú: ${a.notes}</small>
                            </c:if>
                        </td>
                        <td><span class="badge badge-${a.status}">${a.statusLabel}</span></td>
                        <td>
                            <c:if test="${a.status == 'PENDING'}">
                                <div class="inline-form">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/appointments">
                                        <input type="hidden" name="appointmentId" value="${a.id}">
                                        <input type="hidden" name="action" value="confirm">
                                        <button type="submit" class="btn btn-sm btn-success">Xác nhận</button>
                                    </form>
                                    <form method="post" action="${pageContext.request.contextPath}/admin/appointments">
                                        <input type="hidden" name="appointmentId" value="${a.id}">
                                        <input type="hidden" name="action" value="cancel">
                                        <button type="submit" class="btn btn-sm btn-outline" style="color:#dc2626;border-color:#fecaca;">Từ chối</button>
                                    </form>
                                </div>
                            </c:if>
                            <c:if test="${a.status == 'CONFIRMED'}">
                                <form method="post" action="${pageContext.request.contextPath}/admin/appointments" class="inline-form">
                                    <input type="hidden" name="appointmentId" value="${a.id}">
                                    <input type="hidden" name="action" value="checkin">
                                    <select class="form-control" name="mechanicId" style="width:155px;padding:6px 8px;font-size:0.82rem;" required>
                                        <option value="">-- Chọn KTV --</option>
                                        <c:forEach var="m" items="${mechanics}">
                                            <option value="${m.id}">${m.fullName}</option>
                                        </c:forEach>
                                    </select>
                                    <button type="submit" class="btn btn-sm btn-primary">Tiếp nhận xe</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
