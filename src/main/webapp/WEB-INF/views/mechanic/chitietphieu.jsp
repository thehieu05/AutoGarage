<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="tieuDeTrang" value="Xử lý Phiếu ${phieu.maPhieu}" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-header">
    <div>
        <div style="display:flex;align-items:center;gap:12px;flex-wrap:wrap;">
            <h1>Phiếu: ${phieu.maPhieu}</h1>
            <span class="license-plate">${phieu.bienSo}</span>
        </div>
        <p class="page-subtitle">
            ${phieu.thongTinXe} • Khách hàng: <strong>${phieu.tenKhachHang}</strong> (${phieu.sdtKhachHang})
        </p>
    </div>
    <a class="btn btn-outline" href="${pageContext.request.contextPath}/mechanic/orders"><svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M19 12H5M11 18l-6-6 6-6"/></svg> Danh sách công việc</a>
</div>

<div class="stepper">
    <div class="step-item ${phieu.trangThai == 'RECEIVED' ? 'current' : 'done'}">1. Tiếp nhận</div>
    <div class="step-item ${phieu.trangThai == 'DIAGNOSING' ? 'current' : (phieu.trangThai == 'REPAIRING' || phieu.trangThai == 'COMPLETED' || phieu.trangThai == 'PAID' ? 'done' : '')}">2. Kiểm tra</div>
    <div class="step-item ${phieu.trangThai == 'REPAIRING' ? 'current' : (phieu.trangThai == 'COMPLETED' || phieu.trangThai == 'PAID' ? 'done' : '')}">3. Đang sửa chữa</div>
    <div class="step-item ${phieu.trangThai == 'COMPLETED' ? 'current' : (phieu.trangThai == 'PAID' ? 'done' : '')}">4. Hoàn thành</div>
    <div class="step-item ${phieu.trangThai == 'PAID' ? 'done' : ''}">5. Đã thanh toán</div>
</div>

<div class="card">
    <div class="card-title">
        <span>Cập nhật Chẩn đoán &amp; Trạng thái sửa chữa</span>
        <span class="badge badge-${phieu.trangThai}">${phieu.tenTrangThai}</span>
    </div>
    <form method="post" action="${pageContext.request.contextPath}/mechanic/order-detail">
        <input type="hidden" name="orderId" value="${phieu.id}">
        <input type="hidden" name="action" value="updateProgress">
        <div class="form-group">
            <label>Kết quả kiểm tra &amp; chẩn đoán kỹ thuật</label>
            <textarea class="form-control" name="diagnosis" ${phieu.trangThai == 'PAID' ? 'readonly' : ''}>${phieu.chanDoan}</textarea>
        </div>
        <div class="form-grid">
            <div class="form-group">
                <label>Cập nhật trạng thái</label>
                <select class="form-control" name="status" ${phieu.trangThai == 'PAID' ? 'disabled' : ''}>
                    <option value="RECEIVED" ${phieu.trangThai == 'RECEIVED' ? 'selected' : ''}>RECEIVED — Đã tiếp nhận</option>
                    <option value="DIAGNOSING" ${phieu.trangThai == 'DIAGNOSING' ? 'selected' : ''}>DIAGNOSING — Đang kiểm tra / chẩn đoán</option>
                    <option value="REPAIRING" ${phieu.trangThai == 'REPAIRING' ? 'selected' : ''}>REPAIRING — Đang sửa chữa</option>
                    <option value="COMPLETED" ${phieu.trangThai == 'COMPLETED' ? 'selected' : ''}>COMPLETED — Hoàn thành sửa (Chờ thanh toán)</option>
                </select>
            </div>
        </div>
        <c:if test="${phieu.trangThai != 'PAID'}">
            <button type="submit" class="btn btn-primary">Lưu cập nhật tiến độ</button>
        </c:if>
    </form>
</div>

<div class="grid-2">
    <div class="card">
        <div class="card-title">Hạng mục Dịch vụ thực hiện</div>
        <c:if test="${phieu.trangThai != 'PAID'}">
            <form method="post" action="${pageContext.request.contextPath}/mechanic/order-detail" class="inline-form" style="margin-bottom:16px;width:100%;">
                <input type="hidden" name="orderId" value="${phieu.id}">
                <input type="hidden" name="action" value="addService">
                <select class="form-control" name="serviceId" style="flex:1;min-width:190px;" required>
                    <c:forEach var="s" items="${tatCaDichVu}">
                        <option value="${s.id}">${s.maDichVu} - ${s.ten} (<fmt:formatNumber value="${s.donGia}" type="number" groupingUsed="true"/> đ)</option>
                    </c:forEach>
                </select>
                <input class="form-control" type="number" name="quantity" value="1" min="1" style="width:72px;">
                <button type="submit" class="btn btn-sm btn-primary">+ Thêm</button>
            </form>
        </c:if>
        <table>
            <thead>
                <tr><th>Dịch vụ</th><th class="text-center">SL</th><th class="text-right">Thành tiền</th><th></th></tr>
            </thead>
            <tbody>
                <c:forEach var="s" items="${phieu.dsDichVu}">
                    <tr>
                        <td>${s.tenDichVu}</td>
                        <td class="text-center">${s.soLuong}</td>
                        <td class="text-right"><fmt:formatNumber value="${s.thanhTien}" type="number" groupingUsed="true"/> đ</td>
                        <td class="text-right">
                            <c:if test="${phieu.trangThai != 'PAID'}">
                                <form method="post" action="${pageContext.request.contextPath}/mechanic/order-detail">
                                    <input type="hidden" name="orderId" value="${phieu.id}">
                                    <input type="hidden" name="action" value="removeService">
                                    <input type="hidden" name="itemId" value="${s.id}">
                                    <button type="submit" class="btn btn-sm btn-outline" style="color:#dc2626;border-color:#fecaca;">&times;</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>

    <div class="card">
        <div class="card-title">Phụ tùng xuất kho thay thế</div>
        <c:if test="${phieu.trangThai != 'PAID'}">
            <form method="post" action="${pageContext.request.contextPath}/mechanic/order-detail" class="inline-form" style="margin-bottom:16px;width:100%;">
                <input type="hidden" name="orderId" value="${phieu.id}">
                <input type="hidden" name="action" value="addPart">
                <select class="form-control" name="partId" style="flex:1;min-width:190px;" required>
                    <c:forEach var="p" items="${tatCaPhuTung}">
                        <option value="${p.id}">
                            ${p.maPhuTung} - ${p.ten} (Tồn: ${p.soLuongTon} ${p.donViTinh} | <fmt:formatNumber value="${p.donGia}" type="number" groupingUsed="true"/> đ)
                        </option>
                    </c:forEach>
                </select>
                <input class="form-control" type="number" name="quantity" value="1" min="1" style="width:72px;">
                <button type="submit" class="btn btn-sm btn-primary">+ Xuất kho</button>
            </form>
        </c:if>
        <table>
            <thead>
                <tr><th>Phụ tùng</th><th class="text-center">SL</th><th class="text-right">Thành tiền</th><th></th></tr>
            </thead>
            <tbody>
                <c:forEach var="p" items="${phieu.dsPhuTung}">
                    <tr>
                        <td>${p.tenPhuTung}</td>
                        <td class="text-center">${p.soLuong} ${p.donViTinh}</td>
                        <td class="text-right"><fmt:formatNumber value="${p.thanhTien}" type="number" groupingUsed="true"/> đ</td>
                        <td class="text-right">
                            <c:if test="${phieu.trangThai != 'PAID'}">
                                <form method="post" action="${pageContext.request.contextPath}/mechanic/order-detail">
                                    <input type="hidden" name="orderId" value="${phieu.id}">
                                    <input type="hidden" name="action" value="removePart">
                                    <input type="hidden" name="itemId" value="${p.id}">
                                    <button type="submit" class="btn btn-sm btn-outline" style="color:#dc2626;border-color:#fecaca;">&times;</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<c:set var="duongDanGui" value="/mechanic/order-detail" scope="request"/>
<jsp:include page="/WEB-INF/views/common/phatsinh.jsp"/>

<c:choose>
    <c:when test="${phieu.trangThai == 'PAID'}">
        <jsp:include page="/WEB-INF/views/common/suckhoexe.jsp"/>
    </c:when>
    <c:otherwise>
        <div class="card">
            <div class="card-title">Phiếu sức khỏe xe</div>
            <form method="post" action="${pageContext.request.contextPath}/mechanic/order-detail">
                <input type="hidden" name="orderId" value="${phieu.id}">
                <input type="hidden" name="action" value="saveInspection">
                <c:forEach var="it" items="${sucKhoeXe}" varStatus="vs">
                    <div class="inspect-row">
                        <strong><c:out value="${it.tenHangMuc}"/></strong>
                        <div class="inspect-opts">
                            <label class="io-GOOD"><input type="radio" name="inspect_status_${vs.index}" value="GOOD" ${it.trangThai == 'GOOD' ? 'checked' : ''}><span>Tốt</span></label>
                            <label class="io-WARNING"><input type="radio" name="inspect_status_${vs.index}" value="WARNING" ${it.trangThai == 'WARNING' ? 'checked' : ''}><span>Lưu ý</span></label>
                            <label class="io-CRITICAL"><input type="radio" name="inspect_status_${vs.index}" value="CRITICAL" ${it.trangThai == 'CRITICAL' ? 'checked' : ''}><span>Thay ngay</span></label>
                        </div>
                        <input class="form-control" name="inspect_note_${vs.index}" maxlength="255" placeholder="Ghi chú" aria-label="Ghi chú" value="<c:out value='${it.ghiChu}'/>">
                    </div>
                </c:forEach>
                <button type="submit" class="btn btn-primary" style="margin-top:14px;">Lưu phiếu sức khỏe</button>
            </form>
        </div>
    </c:otherwise>
</c:choose>

<div class="card" style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:14px;">
    <div>
        <span style="color:#5a6a63;">Tiền công dịch vụ:</span> <strong><fmt:formatNumber value="${phieu.tongTienCong}" type="number" groupingUsed="true"/> đ</strong>
        &nbsp;|&nbsp;
        <span style="color:#5a6a63;">Tiền phụ tùng:</span> <strong><fmt:formatNumber value="${phieu.tongTienPhuTung}" type="number" groupingUsed="true"/> đ</strong>
    </div>
    <div style="font-size:1.35rem;color:#0b6b50;font-weight:800;">
        Tổng cộng: <fmt:formatNumber value="${phieu.tongTien}" type="number" groupingUsed="true"/> đ
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
