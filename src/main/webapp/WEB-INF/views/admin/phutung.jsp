<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="tieuDeTrang" value="Quản lý Kho Phụ tùng" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>Quản lý Kho Phụ tùng &amp; Vật tư</h1>
        <p class="page-subtitle">Theo dõi định mức tồn kho trực quan, nhập hàng nhanh và cảnh báo sắp hết phụ tùng</p>
    </div>
    <form class="search-box search-form" method="get" action="${pageContext.request.contextPath}/admin/parts">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
        <input class="form-control" type="search" name="q" value="<c:out value='${q}'/>" placeholder="Tìm mã, tên, thương hiệu phụ tùng...">
        <button type="submit" class="btn btn-primary btn-sm">Tìm</button>
        <label class="low-stock-toggle"><input type="checkbox" name="low" value="1" ${chiSapHet ? 'checked' : ''} onchange="this.form.submit()"> Sắp hết</label>
        <c:if test="${not empty q || chiSapHet}"><a class="btn btn-outline btn-sm" href="${pageContext.request.contextPath}/admin/parts">Xóa lọc</a></c:if>
    </form>
</div>

<div class="card">
    <div class="card-title">${not empty phuTungSua ? 'Cập nhật thông tin phụ tùng' : 'Thêm phụ tùng mới vào kho'}</div>
    <form method="post" action="${pageContext.request.contextPath}/admin/parts">
        <c:if test="${not empty phuTungSua}">
            <input type="hidden" name="id" value="${phuTungSua.id}">
        </c:if>
        <div class="form-grid">
            <div class="form-group">
                <label>Mã phụ tùng *</label>
                <input class="form-control" type="text" name="partCode" value="${phuTungSua.maPhuTung}" placeholder="VD: PT11" required>
            </div>
            <div class="form-group">
                <label>Tên phụ tùng *</label>
                <input class="form-control" type="text" name="name" value="${phuTungSua.ten}" required>
            </div>
            <div class="form-group">
                <label>Thương hiệu</label>
                <input class="form-control" type="text" name="brand" value="${phuTungSua.hangXe}" placeholder="Bosch, Denso, Castrol...">
            </div>
            <div class="form-group">
                <label>Đơn vị tính *</label>
                <input class="form-control" type="text" name="unit" value="${not empty phuTungSua ? phuTungSua.donViTinh : 'Cái'}" required>
            </div>
            <div class="form-group">
                <label>Đơn giá bán (VNĐ) *</label>
                <input class="form-control" type="number" name="unitPrice" value="${not empty phuTungSua ? phuTungSua.donGia : 100000}" min="0" required>
            </div>
            <div class="form-group">
                <label>Số lượng tồn kho *</label>
                <input class="form-control" type="number" name="stockQuantity" value="${not empty phuTungSua ? phuTungSua.soLuongTon : 10}" min="0" required>
            </div>
            <div class="form-group">
                <label>Định mức cảnh báo *</label>
                <input class="form-control" type="number" name="minStock" value="${not empty phuTungSua ? phuTungSua.tonToiThieu : 5}" min="0" required>
            </div>
        </div>
        <div class="form-group">
            <label>Mô tả kỹ thuật</label>
            <input class="form-control" type="text" name="description" value="${phuTungSua.moTa}">
        </div>
        <button type="submit" class="btn btn-primary">${not empty phuTungSua ? 'Lưu cập nhật' : '+ Thêm phụ tùng'}</button>
        <c:if test="${not empty phuTungSua}">
            <a class="btn btn-outline" href="${pageContext.request.contextPath}/admin/parts">Hủy sửa</a>
        </c:if>
    </form>
</div>

<div class="card">
    <div class="table-wrap">
        <table id="partsTable">
            <thead>
                <tr>
                    <th>Mã</th>
                    <th>Phụ tùng / Thương hiệu</th>
                    <th class="text-right">Đơn giá</th>
                    <th class="text-center">Tồn kho</th>
                    <th>Nhập thêm kho</th>
                    <th class="text-right">Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="p" items="${dsPhuTung}">
                    <c:set var="pct" value="${p.tonToiThieu > 0 ? (p.soLuongTon * 100 / (p.tonToiThieu * 3)) : 100}"/>
                    <c:if test="${pct > 100}"><c:set var="pct" value="100"/></c:if>
                    <tr>
                        <td><strong>${p.maPhuTung}</strong></td>
                        <td>
                            <strong>${p.ten}</strong><br>
                            <small style="color:#5a6a63;">${p.hangXe} — ${p.moTa}</small>
                        </td>
                        <td class="text-right"><strong><fmt:formatNumber value="${p.donGia}" type="number" groupingUsed="true"/> đ</strong> / ${p.donViTinh}</td>
                        <td class="text-center">
                            <span class="badge ${p.sapHet ? 'badge-LOW' : 'badge-ACTIVE'}">
                                ${p.soLuongTon} ${p.donViTinh}
                            </span>
                            <div class="stock-bar">
                                <div class="stock-fill ${p.sapHet ? 'low' : ''}" style="width:${pct}%;"></div>
                            </div>
                            <c:if test="${p.sapHet}">
                                <small style="color:#dc2626;font-weight:700;">Sắp hết (&le; ${p.tonToiThieu})</small>
                            </c:if>
                        </td>
                        <td>
                            <form method="post" action="${pageContext.request.contextPath}/admin/parts" class="inline-form">
                                <input type="hidden" name="action" value="importStock">
                                <input type="hidden" name="partId" value="${p.id}">
                                <input class="form-control" type="number" name="importQty" value="10" min="1" style="width:72px;padding:6px 8px;">
                                <button type="submit" class="btn btn-sm btn-success">+ Nhập</button>
                            </form>
                        </td>
                        <td class="text-right">
                            <a class="btn btn-sm btn-outline" href="${pageContext.request.contextPath}/admin/parts?editId=${p.id}">Sửa</a>
                            <form method="post" action="${pageContext.request.contextPath}/admin/parts" style="display:inline;"
                                  onsubmit="return confirm('Xóa phụ tùng ${p.maPhuTung}?');">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${p.id}">
                                <button type="submit" class="btn btn-sm btn-outline" style="color:#dc2626;border-color:#fecaca;">Xóa</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
    <%@ include file="/WEB-INF/views/common/phantrang.jsp" %>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
