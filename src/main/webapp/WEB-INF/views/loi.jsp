<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="tieuDeTrang" value="Thông báo lỗi" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="card text-center" style="max-width:520px;margin:48px auto;padding:40px 28px;">
    <div style="width:60px;height:60px;border-radius:16px;background:#fee2e2;color:#dc2626;display:inline-flex;align-items:center;justify-content:center;margin-bottom:16px;">
        <svg width="30" height="30" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/>
        </svg>
    </div>
    <h1 style="font-size:1.5rem;margin-bottom:8px;">Không thể xử lý yêu cầu</h1>
    <p class="page-subtitle" style="margin-bottom:24px;">
        Trang bạn tìm không tồn tại hoặc kết nối đến cơ sở dữ liệu MySQL đang gián đoạn.
    </p>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/home">Quay về Trang chủ</a>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
