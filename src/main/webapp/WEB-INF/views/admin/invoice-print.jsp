<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Hóa đơn ${invoice.invoiceCode}" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-header no-print">
    <div>
        <h1>Hóa đơn thanh toán: ${invoice.invoiceCode}</h1>
        <p class="page-subtitle">Mẫu in chuẩn A4 — sẵn sàng xuất PDF hoặc in trực tiếp gửi khách hàng</p>
    </div>
    <div class="inline-form">
        <button type="button" class="btn btn-primary" onclick="window.print()">&#128424; In Hóa đơn</button>
        <button type="button" class="btn btn-success" onclick="savePdf()">&#128196; Lưu PDF</button>
        <a class="btn btn-outline" href="${pageContext.request.contextPath}/admin/invoices"><svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M19 12H5M11 18l-6-6 6-6"/></svg> Danh sách hóa đơn</a>
    </div>
</div>

<div class="invoice-sheet">
    <div style="display:flex;justify-content:space-between;align-items:flex-start;border-bottom:2.5px solid #101c18;padding-bottom:18px;margin-bottom:24px;flex-wrap:wrap;gap:16px;">
        <div>
            <h2 style="color:#101c18;font-size:1.55rem;font-weight:800;letter-spacing:-0.4px;">AUTOGARAGE PRO</h2>
            <div style="font-size:0.86rem;color:#465750;margin-top:4px;">Trung tâm Bảo dưỡng &amp; Sửa chữa Ô tô Chuyên nghiệp</div>
            <div style="font-size:0.86rem;color:#465750;">182 Lê Duẩn, TP. Vinh, Nghệ An • Hotline: 0901 000 001</div>
        </div>
        <div class="text-right">
            <h3 style="color:#0b6b50;font-size:1.15rem;font-weight:800;">HÓA ĐƠN DỊCH VỤ SỬA CHỮA</h3>
            <div style="font-size:0.88rem;margin-top:4px;">Số HĐ: <strong>${invoice.invoiceCode}</strong> | Phiếu: <strong>${order.orderCode}</strong></div>
            <div style="font-size:0.86rem;color:#5a6a63;">Ngày xuất: <fmt:formatDate value="${invoice.paidAt}" pattern="dd/MM/yyyy HH:mm"/></div>
            <div style="margin-top:8px;"><span class="paid-stamp">ĐÃ THANH TOÁN</span></div>
        </div>
    </div>

    <div class="grid-2" style="background:#f6f9f7;border:1px solid #dde5e1;border-radius:10px;padding:16px 20px;margin-bottom:24px;">
        <div>
            <div style="font-size:0.75rem;font-weight:800;color:#5a6a63;text-transform:uppercase;margin-bottom:4px;">Thông tin Khách hàng</div>
            <div style="font-weight:700;font-size:1rem;">${order.customerName}</div>
            <div style="font-size:0.88rem;color:#465750;">Điện thoại: ${order.customerPhone}</div>
        </div>
        <div>
            <div style="font-size:0.75rem;font-weight:800;color:#5a6a63;text-transform:uppercase;margin-bottom:4px;">Thông tin Phương tiện</div>
            <div style="margin-top:2px;"><span class="license-plate" style="font-size:0.9rem;padding:2px 9px;">${order.licensePlate}</span></div>
            <div style="font-size:0.88rem;color:#465750;margin-top:4px;">${order.vehicleInfo}</div>
        </div>
    </div>

    <h4 style="margin-bottom:10px;color:#101c18;">I. Hạng mục Công dịch vụ</h4>
    <table style="margin-bottom:22px;">
        <thead>
            <tr>
                <th style="width:52px;">STT</th>
                <th>Tên dịch vụ</th>
                <th class="text-center">SL</th>
                <th class="text-right">Đơn giá</th>
                <th class="text-right">Thành tiền</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="s" items="${order.services}" varStatus="st">
                <tr>
                    <td>${st.count}</td>
                    <td>${s.serviceName}</td>
                    <td class="text-center">${s.quantity}</td>
                    <td class="text-right"><fmt:formatNumber value="${s.unitPrice}" type="number" groupingUsed="true"/> đ</td>
                    <td class="text-right"><strong><fmt:formatNumber value="${s.subtotal}" type="number" groupingUsed="true"/> đ</strong></td>
                </tr>
            </c:forEach>
        </tbody>
    </table>

    <h4 style="margin-bottom:10px;color:#101c18;">II. Phụ tùng &amp; Vật tư thay thế</h4>
    <table style="margin-bottom:24px;">
        <thead>
            <tr>
                <th style="width:52px;">STT</th>
                <th>Tên phụ tùng</th>
                <th class="text-center">SL</th>
                <th class="text-right">Đơn giá</th>
                <th class="text-right">Thành tiền</th>
            </tr>
        </thead>
        <tbody>
            <c:forEach var="p" items="${order.parts}" varStatus="st">
                <tr>
                    <td>${st.count}</td>
                    <td>${p.partName}</td>
                    <td class="text-center">${p.quantity} ${p.unit}</td>
                    <td class="text-right"><fmt:formatNumber value="${p.unitPrice}" type="number" groupingUsed="true"/> đ</td>
                    <td class="text-right"><strong><fmt:formatNumber value="${p.subtotal}" type="number" groupingUsed="true"/> đ</strong></td>
                </tr>
            </c:forEach>
        </tbody>
    </table>

    <div style="border-top:2px solid #dde5e1;padding-top:16px;text-align:right;">
        <div style="margin-bottom:4px;">Tổng tiền công dịch vụ: <strong><fmt:formatNumber value="${order.totalServiceCost}" type="number" groupingUsed="true"/> đ</strong></div>
        <div style="margin-bottom:4px;">Tổng tiền phụ tùng: <strong><fmt:formatNumber value="${order.totalPartCost}" type="number" groupingUsed="true"/> đ</strong></div>
        <div style="margin-bottom:8px;">Chiết khấu / Giảm giá: <strong style="color:#059669;">- <fmt:formatNumber value="${invoice.discount}" type="number" groupingUsed="true"/> đ</strong></div>
        <div style="font-size:1.45rem;font-weight:800;color:#0b6b50;margin-top:6px;">
            TỔNG THANH TOÁN: <fmt:formatNumber value="${invoice.totalAmount}" type="number" groupingUsed="true"/> đ
        </div>
        <div style="font-size:0.84rem;color:#5a6a63;margin-top:6px;">
            Phương thức thanh toán: <strong>${invoice.paymentMethodLabel}</strong>
        </div>
    </div>

    <div class="invoice-qr">
        <img src="${qrUrl}" alt="Mã VietQR" width="132" height="132">
        <div>
            <div style="font-weight:800;color:#101c18;margin-bottom:4px;">Thông tin chuyển khoản (VietQR)</div>
            <div>Ngân hàng: <strong>${bankId}</strong> — Số tài khoản: <strong>${bankAccountNo}</strong></div>
            <div>Chủ tài khoản: <strong>${bankAccountName}</strong></div>
            <div>Nội dung chuyển khoản: <strong>${invoice.invoiceCode}</strong></div>
            <div style="color:#5a6a63;font-size:0.8rem;margin-top:4px;">Quét mã bằng ứng dụng ngân hàng bất kỳ — số tiền và nội dung được điền sẵn.</div>
        </div>
    </div>

    <div class="invoice-qr">
        <img src="${trackQrUrl}" alt="Mã QR tra cứu" width="100" height="100">
        <div><strong>Tra cứu phiếu sửa chữa</strong><br>Quét mã để xem tiến độ và tình trạng xe.</div>
    </div>

    <div style="display:flex;justify-content:space-between;margin-top:48px;text-align:center;">
        <div style="width:42%;">
            <strong>Đại diện Khách hàng</strong><br>
            <small style="color:#5a6a63;">(Ký, ghi rõ họ tên)</small>
        </div>
        <div style="width:42%;">
            <strong>Nhân viên Thu ngân</strong><br>
            <small style="color:#5a6a63;">${invoice.createdByName}</small>
        </div>
    </div>
</div>

<script>
    // Mo hop thoai in cua trinh duyet voi ten file goi y = ma hoa don -> chon "Save as PDF / Microsoft Print to PDF"
    function savePdf() {
        var oldTitle = document.title;
        document.title = '${invoice.invoiceCode}';
        window.print();
        setTimeout(function () { document.title = oldTitle; }, 1000);
    }
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
