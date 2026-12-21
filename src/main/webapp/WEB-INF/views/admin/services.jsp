<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Quản lý Dịch vụ" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>Quản lý Danh mục Dịch vụ</h1>
        <p class="page-subtitle">Cập nhật danh mục bảo dưỡng, sửa chữa và bảng giá niêm yết của Gara</p>
    </div>
    <div class="search-box">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
        <input class="form-control" type="text" data-table-search="servicesTable" placeholder="Tìm mã, tên dịch vụ, nhóm...">
    </div>
</div>

<div class="card">
    <div class="card-title">${not empty editService ? 'Cập nhật thông tin dịch vụ' : 'Thêm dịch vụ mới'}</div>
    <form method="post" action="${pageContext.request.contextPath}/admin/services">
        <c:if test="${not empty editService}">
            <input type="hidden" name="id" value="${editService.id}">
        </c:if>
        <div class="form-grid">
            <div class="form-group">
                <label>Mã dịch vụ *</label>
                <input class="form-control" type="text" name="serviceCode" value="${editService.serviceCode}" placeholder="VD: DV09" required>
            </div>
            <div class="form-group">
                <label>Tên dịch vụ *</label>
                <input class="form-control" type="text" name="name" value="${editService.name}" required>
            </div>
            <div class="form-group">
                <label>Nhóm dịch vụ *</label>
                <input class="form-control" type="text" name="category" value="${editService.category}" placeholder="Bảo dưỡng, Động cơ, Gầm - Phanh..." required>
            </div>
            <div class="form-group">
                <label>Đơn giá (VNĐ) *</label>
                <input class="form-control" type="number" name="price" value="${not empty editService ? editService.price : 300000}" min="0" required>
            </div>
            <div class="form-group">
                <label>Thời gian ước tính (phút) *</label>
                <input class="form-control" type="number" name="estimatedMinutes" value="${not empty editService ? editService.estimatedMinutes : 60}" min="10" required>
            </div>
            <div class="form-group">
                <label>Trạng thái hiển thị</label>
                <select class="form-control" name="isActive">
                    <option value="1" ${empty editService || editService.active ? 'selected' : ''}>Đang cung cấp</option>
                    <option value="0" ${not empty editService && !editService.active ? 'selected' : ''}>Tạm ngưng</option>
                </select>
            </div>
        </div>
        <div class="form-group">
            <label>Mô tả chi tiết</label>
            <textarea class="form-control" name="description">${editService.description}</textarea>
        </div>
        <button type="submit" class="btn btn-primary">${not empty editService ? 'Lưu cập nhật' : '+ Thêm dịch vụ'}</button>
        <c:if test="${not empty editService}">
            <a class="btn btn-outline" href="${pageContext.request.contextPath}/admin/services">Hủy sửa</a>
        </c:if>
    </form>
</div>

<div class="card">
    <div class="table-wrap">
        <table id="servicesTable">
            <thead>
                <tr>
                    <th>Mã</th>
                    <th>Tên dịch vụ</th>
                    <th>Nhóm</th>
                    <th class="text-right">Đơn giá</th>
                    <th class="text-center">Thời gian</th>
                    <th class="text-center">Trạng thái</th>
                    <th class="text-right">Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="s" items="${services}">
                    <tr>
                        <td><strong>${s.serviceCode}</strong></td>
                        <td>
                            <div style="display:flex;align-items:center;gap:12px;">
                                <img class="booking-srv-thumb" src="${not empty s.imageUrl ? s.imageUrl : pageContext.request.contextPath.concat('/assets/images/').concat(s.imageFileName)}" loading="lazy" onerror="this.onerror=null;this.src='${pageContext.request.contextPath}/assets/images/${s.imageFileName}'" alt="${s.name}">
                                <div>
                                    <strong>${s.name}</strong><br>
                                    <small style="color:#64748b;">${s.description}</small>
                                </div>
                            </div>
                        </td>
                        <td><span class="service-cat" style="margin:0;">${s.category}</span></td>
                        <td class="text-right"><strong><fmt:formatNumber value="${s.price}" type="number" groupingUsed="true"/> đ</strong></td>
                        <td class="text-center"><span class="spec-pill">~${s.estimatedMinutes} phút</span></td>
                        <td class="text-center">
                            <span class="badge ${s.active ? 'badge-ACTIVE' : 'badge-INACTIVE'}">
                                ${s.active ? 'Hoạt động' : 'Tạm ngưng'}
                            </span>
                        </td>
                        <td class="text-right">
                            <a class="btn btn-sm btn-outline" href="${pageContext.request.contextPath}/admin/services?editId=${s.id}">Sửa</a>
                            <form method="post" action="${pageContext.request.contextPath}/admin/services" style="display:inline;"
                                  onsubmit="return confirm('Xóa dịch vụ ${s.serviceCode}?');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${s.id}">
                                <button type="submit" class="btn btn-sm btn-outline" style="color:#dc2626;border-color:#fecaca;">Xóa</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
