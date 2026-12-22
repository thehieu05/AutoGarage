<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- phân trang --%>
<c:if test="${tongSoDong > 0}">
    <c:set var="tuDong" value="${(trangHienTai - 1) * soDongMoiTrang + 1}"/>
    <c:set var="denDong" value="${trangHienTai * soDongMoiTrang > tongSoDong ? tongSoDong : trangHienTai * soDongMoiTrang}"/>
    <div class="pagination-bar no-print">
        <div class="pagination-info">
            Hiển thị <strong>${tuDong}–${denDong}</strong> / <strong>${tongSoDong}</strong> bản ghi
        </div>
        <c:if test="${tongSoTrang > 1}">
            <nav class="pagination">
                <c:choose>
                    <c:when test="${trangHienTai > 1}">
                        <a class="page-link" href="${linkTrang}&page=${trangHienTai - 1}">&laquo; Trước</a>
                    </c:when>
                    <c:otherwise><span class="page-link disabled">&laquo; Trước</span></c:otherwise>
                </c:choose>

                <c:set var="trangDau" value="${trangHienTai - 2 < 1 ? 1 : trangHienTai - 2}"/>
                <c:set var="trangCuoi" value="${trangDau + 4 > tongSoTrang ? tongSoTrang : trangDau + 4}"/>
                <c:if test="${trangCuoi - 4 < trangDau && trangCuoi - 4 >= 1}">
                    <c:set var="trangDau" value="${trangCuoi - 4}"/>
                </c:if>

                <c:if test="${trangDau > 1}">
                    <a class="page-link" href="${linkTrang}&page=1">1</a>
                    <c:if test="${trangDau > 2}"><span class="page-link dots">…</span></c:if>
                </c:if>
                <c:forEach var="i" begin="${trangDau}" end="${trangCuoi}">
                    <a class="page-link ${i == trangHienTai ? 'active' : ''}" href="${linkTrang}&page=${i}">${i}</a>
                </c:forEach>
                <c:if test="${trangCuoi < tongSoTrang}">
                    <c:if test="${trangCuoi < tongSoTrang - 1}"><span class="page-link dots">…</span></c:if>
                    <a class="page-link" href="${linkTrang}&page=${tongSoTrang}">${tongSoTrang}</a>
                </c:if>

                <c:choose>
                    <c:when test="${trangHienTai < tongSoTrang}">
                        <a class="page-link" href="${linkTrang}&page=${trangHienTai + 1}">Sau &raquo;</a>
                    </c:when>
                    <c:otherwise><span class="page-link disabled">Sau &raquo;</span></c:otherwise>
                </c:choose>
            </nav>
        </c:if>
    </div>
</c:if>
<c:if test="${tongSoDong == 0}">
    <div class="empty-result">Không tìm thấy bản ghi nào<c:if test="${not empty q}"> khớp với từ khóa "<strong><c:out value="${q}"/></strong>"</c:if>.</div>
</c:if>
