<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Xe của tôi" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>Gara Xe cá nhân</h1>
        <p class="page-subtitle">Quản lý danh sách xe của bạn để đặt lịch bảo dưỡng chỉ với 1 lần chạm</p>
    </div>
    <a class="btn btn-accent" href="${pageContext.request.contextPath}/customer/booking">+ Đặt lịch sửa xe</a>
</div>

<div class="card">
    <div class="card-title">
        <span>Danh sách xe đã đăng ký (${vehicles.size()} xe)</span>
    </div>
    <c:choose>
        <c:when test="${empty vehicles}">
            <p class="page-subtitle">Bạn chưa thêm xe nào. Hãy điền thông tin ở khung bên dưới.</p>
        </c:when>
        <c:otherwise>
            <div class="vehicle-grid">
                <c:forEach var="v" items="${vehicles}">
                    <div class="vehicle-card">
                        <div>
                            <div style="display:flex;justify-content:space-between;align-items:center;gap:10px;margin-bottom:12px;">
                                <span class="license-plate">${v.licensePlate}</span>
                                <span class="spec-pill">Đời ${v.manufactureYear}</span>
                            </div>
                            <h3 style="font-size:1.08rem;font-weight:800;color:#101c18;">${v.brand} ${v.model}</h3>
                            <div class="vehicle-specs">
                                <c:if test="${not empty v.color}">
                                    <span class="spec-pill">Màu: ${v.color}</span>
                                </c:if>
                                <span class="spec-pill">
                                    ODO: <fmt:formatNumber value="${v.mileage}" type="number" groupingUsed="true"/> km
                                </span>
                            </div>
                            <div class="km-reminder km-${v.serviceUrgency}">
                                <div class="km-head">
                                    <span>Bảo dưỡng tiếp theo: <strong><fmt:formatNumber value="${v.nextServiceKm}" type="number"/> km</strong></span>
                                    <span>còn <fmt:formatNumber value="${v.kmToNextService}" type="number"/> km</span>
                                </div>
                                <div class="km-bar"><i style="width:${v.serviceProgress}%"></i></div>
                                <c:set var="svcId" value="${v.majorServiceNext ? majorServiceId : minorServiceId}"/>
                                <c:if test="${v.serviceUrgency != 'ok' && not empty svcId}">
                                    <a class="btn btn-sm btn-accent" href="${pageContext.request.contextPath}/customer/booking?vehicleId=${v.id}&serviceId=${svcId}">Đặt lịch bảo dưỡng</a>
                                </c:if>
                            </div>
                        </div>

                        <div style="display:flex;justify-content:space-between;align-items:center;padding-top:12px;border-top:1px dashed #dde5e1;">
                            <a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/customer/booking?vehicleId=${v.id}">Đặt lịch xe này</a>
                            <form method="post" action="${pageContext.request.contextPath}/customer/vehicles"
                                  onsubmit="return confirm('Xóa xe ${v.licensePlate} khỏi danh sách?');" style="display:inline;">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${v.id}">
                                <button type="submit" class="btn btn-sm btn-outline" style="color:#dc2626;border-color:#fecaca;">Xóa</button>
                            </form>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<div class="card">
    <div class="card-title">Đăng ký thêm xe mới</div>
    <form method="post" action="${pageContext.request.contextPath}/customer/vehicles">
        <div class="form-grid">
            <div class="form-group">
                <label>Biển số xe *</label>
                <input class="form-control" type="text" name="licensePlate" placeholder="VD: 37A-123.45" required>
            </div>
            <div class="form-group">
                <label>Hãng xe *</label>
                <input class="form-control" type="text" name="brand" placeholder="Toyota, Honda, Mazda, Ford..." required>
            </div>
            <div class="form-group">
                <label>Dòng xe *</label>
                <input class="form-control" type="text" name="model" placeholder="Vios 1.5G, CX-5, CR-V..." required>
            </div>
            <div class="form-group">
                <label>Năm sản xuất *</label>
                <input class="form-control" type="number" name="manufactureYear" min="1985" max="2030" value="2023" required>
            </div>
            <div class="form-group">
                <label>Màu sơn</label>
                <input class="form-control" type="text" name="color" placeholder="Trắng ngọc trai, Đen, Đỏ...">
            </div>
            <div class="form-group">
                <label>Số km đã đi (ODO)</label>
                <input class="form-control" type="number" name="mileage" min="0" value="0">
            </div>
        </div>
        <button type="submit" class="btn btn-primary">+ Thêm xe vào gara cá nhân</button>
    </form>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
