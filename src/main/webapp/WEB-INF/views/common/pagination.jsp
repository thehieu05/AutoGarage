<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- Thanh phan trang dung chung. Can cac thuoc tinh: currentPage, totalPages, totalItems, pageSize, pageBaseUrl --%>
<c:if test="${totalItems > 0}">
    <c:set var="fromItem" value="${(currentPage - 1) * pageSize + 1}"/>
    <c:set var="toItem" value="${currentPage * pageSize > totalItems ? totalItems : currentPage * pageSize}"/>
    <div class="pagination-bar no-print">
        <div class="pagination-info">
            Hiển thị <strong>${fromItem}–${toItem}</strong> / <strong>${totalItems}</strong> bản ghi
        </div>
        <c:if test="${totalPages > 1}">
            <nav class="pagination">
                <c:choose>
                    <c:when test="${currentPage > 1}">
                        <a class="page-link" href="${pageBaseUrl}&page=${currentPage - 1}">&laquo; Trước</a>
                    </c:when>
                    <c:otherwise><span class="page-link disabled">&laquo; Trước</span></c:otherwise>
                </c:choose>

                <c:set var="startPage" value="${currentPage - 2 < 1 ? 1 : currentPage - 2}"/>
                <c:set var="endPage" value="${startPage + 4 > totalPages ? totalPages : startPage + 4}"/>
                <c:if test="${endPage - 4 < startPage && endPage - 4 >= 1}">
                    <c:set var="startPage" value="${endPage - 4}"/>
                </c:if>

                <c:if test="${startPage > 1}">
                    <a class="page-link" href="${pageBaseUrl}&page=1">1</a>
                    <c:if test="${startPage > 2}"><span class="page-link dots">…</span></c:if>
                </c:if>
                <c:forEach var="i" begin="${startPage}" end="${endPage}">
                    <a class="page-link ${i == currentPage ? 'active' : ''}" href="${pageBaseUrl}&page=${i}">${i}</a>
                </c:forEach>
                <c:if test="${endPage < totalPages}">
                    <c:if test="${endPage < totalPages - 1}"><span class="page-link dots">…</span></c:if>
                    <a class="page-link" href="${pageBaseUrl}&page=${totalPages}">${totalPages}</a>
                </c:if>

                <c:choose>
                    <c:when test="${currentPage < totalPages}">
                        <a class="page-link" href="${pageBaseUrl}&page=${currentPage + 1}">Sau &raquo;</a>
                    </c:when>
                    <c:otherwise><span class="page-link disabled">Sau &raquo;</span></c:otherwise>
                </c:choose>
            </nav>
        </c:if>
    </div>
</c:if>
<c:if test="${totalItems == 0}">
    <div class="empty-result">Không tìm thấy bản ghi nào<c:if test="${not empty q}"> khớp với từ khóa "<strong><c:out value="${q}"/></strong>"</c:if>.</div>
</c:if>
