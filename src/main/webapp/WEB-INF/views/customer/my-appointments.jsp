<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Lịch hẹn của tôi" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>Lịch hẹn sửa chữa của tôi</h1>
        <p class="page-subtitle">Theo dõi trạng thái xác nhận lịch hẹn và chủ động thay đổi kế hoạch</p>
    </div>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/customer/booking">+ Đặt lịch mới</a>
</div>

<div class="card">
    <c:choose>
        <c:when test="${empty appointments}">
            <div class="text-center" style="padding:28px;">
                <p class="page-subtitle" style="margin-bottom:14px;">Bạn chưa có lịch hẹn sửa chữa nào.</p>
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/customer/booking">Đặt lịch ngay</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Mã lịch hẹn</th>
                            <th>Phương tiện</th>
                            <th>Ngày / Giờ hẹn</th>
                            <th>Dịch vụ đăng ký</th>
                            <th>Trạng thái</th>
                            <th class="text-right">Thao tác</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="a" items="${appointments}">
                            <tr>
                                <td><strong>${a.appointmentCode}</strong></td>
                                <td>
                                    <span class="license-plate" style="font-size:0.86rem;padding:2px 8px;">${a.licensePlate}</span>
                                    <div style="font-size:0.8rem;color:#64748b;margin-top:4px;">${a.vehicleInfo}</div>
                                </td>
                                <td>
                                    <strong><fmt:formatDate value="${a.appointmentDate}" pattern="dd/MM/yyyy"/></strong><br>
                                    <span class="spec-pill" style="margin-top:4px;display:inline-block;">${a.timeSlot}</span>
                                </td>
                                <td>
                                    <c:forEach var="srv" items="${a.services}">
                                        <div style="font-size:0.86rem;">&#8226; ${srv.name}</div>
                                    </c:forEach>
                                    <c:if test="${not empty a.notes}">
                                        <small style="color:#64748b;">Ghi chú: ${a.notes}</small>
                                    </c:if>
                                </td>
                                <td>
                                    <span class="badge badge-${a.status}">
                                        <c:choose>
                                            <c:when test="${a.status == 'PENDING'}">Chờ xác nhận</c:when>
                                            <c:when test="${a.status == 'CONFIRMED'}">Đã xác nhận</c:when>
                                            <c:when test="${a.status == 'IN_PROGRESS'}">Đang sửa tại xưởng</c:when>
                                            <c:when test="${a.status == 'COMPLETED'}">Hoàn thành</c:when>
                                            <c:otherwise>Đã hủy</c:otherwise>
                                        </c:choose>
                                    </span>
                                </td>
                                <td class="text-right">
                                    <c:if test="${a.status == 'PENDING' || a.status == 'CONFIRMED'}">
                                        <form method="post" action="${pageContext.request.contextPath}/customer/appointments"
                                              onsubmit="return confirm('Bạn có chắc muốn hủy lịch hẹn ${a.appointmentCode}?');">
                                            <input type="hidden" name="action" value="cancel">
                                            <input type="hidden" name="appointmentId" value="${a.id}">
                                            <button type="submit" class="btn btn-sm btn-outline" style="color:#dc2626;border-color:#fecaca;">Hủy lịch</button>
                                        </form>
                                    </c:if>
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
