<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="tieuDeTrang" value="Lịch hẹn của tôi" scope="request"/>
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
        <c:when test="${empty dsLichHen}">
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
                        <c:forEach var="a" items="${dsLichHen}">
                            <tr>
                                <td><strong>${a.maLichHen}</strong></td>
                                <td>
                                    <span class="license-plate" style="font-size:0.86rem;padding:2px 8px;">${a.bienSo}</span>
                                    <div style="font-size:0.8rem;color:#5a6a63;margin-top:4px;">${a.thongTinXe}</div>
                                </td>
                                <td>
                                    <strong><fmt:formatDate value="${a.ngayHen}" pattern="dd/MM/yyyy"/></strong><br>
                                    <span class="spec-pill" style="margin-top:4px;display:inline-block;">${a.khungGio}</span>
                                </td>
                                <td>
                                    <c:forEach var="srv" items="${a.dsDichVu}">
                                        <div style="font-size:0.86rem;">&#8226; ${srv.ten}</div>
                                    </c:forEach>
                                    <c:if test="${not empty a.ghiChu}">
                                        <small style="color:#5a6a63;">Ghi chú: ${a.ghiChu}</small>
                                    </c:if>
                                </td>
                                <td>
                                    <span class="badge badge-${a.trangThaiHienThi}">${a.tenTrangThaiHienThi}</span>
                                </td>
                                <td class="text-right">
                                    <c:if test="${not empty a.phieuId}">
                                        <a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/customer/history?orderId=${a.phieuId}">${a.trangThaiPhieu == 'COMPLETED' ? 'Thanh toán' : 'Xem tiến độ'}</a>
                                    </c:if>
                                    <c:if test="${a.trangThai == 'PENDING' || a.trangThai == 'CONFIRMED'}">
                                        <form method="post" action="${pageContext.request.contextPath}/customer/appointments"
                                              onsubmit="return confirm('Bạn có chắc muốn hủy lịch hẹn ${a.maLichHen}?');">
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
