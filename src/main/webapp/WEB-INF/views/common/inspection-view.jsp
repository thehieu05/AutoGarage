<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%-- Phieu "Suc khoe xe" chi doc. Can thuoc tinh: inspection --%>
<c:if test="${not empty inspection}">
    <div class="card">
        <div class="card-title">
            <span>Phiếu sức khỏe xe</span>
            <span class="health-legend"><i class="h-GOOD"></i>Tốt <i class="h-WARNING"></i>Cần lưu ý <i class="h-CRITICAL"></i>Cần thay ngay</span>
        </div>
        <div class="health-grid">
            <c:forEach var="it" items="${inspection}">
                <div class="health-item ${not empty it.status ? 'hs-'.concat(it.status) : ''}">
                    <div>
                        <strong><c:out value="${it.itemName}"/></strong>
                        <c:if test="${not empty it.note}"><div class="health-note"><c:out value="${it.note}"/></div></c:if>
                    </div>
                    <span class="health-tag">${not empty it.status ? it.statusLabel : 'Chưa kiểm tra'}</span>
                </div>
            </c:forEach>
        </div>
    </div>
</c:if>
