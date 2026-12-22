<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%-- phiếu sức khỏe xe --%>
<c:if test="${not empty sucKhoeXe}">
    <div class="card">
        <div class="card-title">
            <span>Phiếu sức khỏe xe</span>
            <span class="health-legend"><i class="h-GOOD"></i>Tốt <i class="h-WARNING"></i>Cần lưu ý <i class="h-CRITICAL"></i>Cần thay ngay</span>
        </div>
        <div class="health-grid">
            <c:forEach var="it" items="${sucKhoeXe}">
                <div class="health-item ${not empty it.trangThai ? 'hs-'.concat(it.trangThai) : ''}">
                    <div>
                        <strong><c:out value="${it.tenHangMuc}"/></strong>
                        <c:if test="${not empty it.ghiChu}"><div class="health-note"><c:out value="${it.ghiChu}"/></div></c:if>
                    </div>
                    <span class="health-tag">${not empty it.trangThai ? it.tenTrangThai : 'Chưa kiểm tra'}</span>
                </div>
            </c:forEach>
        </div>
    </div>
</c:if>
