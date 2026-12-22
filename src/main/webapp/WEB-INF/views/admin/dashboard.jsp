<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="pageTitle" value="Dashboard Quản trị" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>Bảng điều khiển Quản trị Gara</h1>
        <p class="page-subtitle">Tổng quan hoạt động đặt lịch, tiến độ sửa chữa trong xưởng, doanh thu và cảnh báo tồn kho</p>
    </div>
    <div class="inline-form">
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/appointments">Duyệt lịch hẹn</a>
        <a class="btn btn-accent" href="${pageContext.request.contextPath}/admin/orders">+ Tiếp nhận xe</a>
    </div>
</div>

<div class="stats-grid">
    <div class="stat-card warning">
        <div>
            <div class="stat-label">Lịch hẹn chờ duyệt</div>
            <div class="stat-value">${stats.pendingAppointments}</div>
            <div class="stat-hint">Cần xác nhận với khách</div>
        </div>
        <div class="stat-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/>
            </svg>
        </div>
    </div>

    <div class="stat-card">
        <div>
            <div class="stat-label">Xe đang sửa tại xưởng</div>
            <div class="stat-value">${stats.activeRepairOrders}</div>
            <div class="stat-hint">Đang kiểm tra / sửa chữa</div>
        </div>
        <div class="stat-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"/>
            </svg>
        </div>
    </div>

    <div class="stat-card success">
        <div>
            <div class="stat-label">Doanh thu tháng này</div>
            <div class="stat-value" style="font-size:1.35rem;">
                <fmt:formatNumber value="${stats.monthlyRevenue}" type="number" groupingUsed="true"/> đ
            </div>
            <div class="stat-hint">Tổng tích lũy: <fmt:formatNumber value="${stats.totalRevenue}" type="number" groupingUsed="true"/> đ</div>
        </div>
        <div class="stat-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="12" y1="1" x2="12" y2="23"/><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"/>
            </svg>
        </div>
    </div>

    <div class="stat-card danger">
        <div>
            <div class="stat-label">Phụ tùng sắp hết kho</div>
            <div class="stat-value">${stats.lowStockPartsCount}</div>
            <div class="stat-hint">Dưới ngưỡng định mức tối thiểu</div>
        </div>
        <div class="stat-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/><line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/>
            </svg>
        </div>
    </div>
</div>

<div class="grid-2 chart-grid">
    <div class="card">
        <div class="card-title">Doanh thu 6 tháng gần nhất</div>
        <div class="chart-box"><canvas id="revenueChart"></canvas></div>
    </div>
    <div class="card">
        <div class="card-title">Lượt xe theo nhóm dịch vụ</div>
        <div class="chart-box"><canvas id="categoryChart"></canvas></div>
        <c:if test="${categoryValues == '[]'}">
            <p class="chart-empty">Chưa có phiếu sửa chữa nào có dịch vụ.</p>
        </c:if>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
<script>
    (function () {
        if (typeof Chart === 'undefined') {
            document.querySelectorAll('.chart-box').forEach(function (box) {
                box.innerHTML = '<p class="chart-empty">Không tải được thư viện biểu đồ (cần kết nối Internet).</p>';
            });
            return;
        }
        Chart.defaults.font.family = "'Be Vietnam Pro', system-ui, sans-serif";
        Chart.defaults.color = '#465750';
        var money = function (v) { return Number(v).toLocaleString('vi-VN') + ' đ'; };

        new Chart(document.getElementById('revenueChart'), {
            type: 'bar',
            data: {
                labels: ${revenueLabels},
                datasets: [{
                    label: 'Doanh thu',
                    data: ${revenueValues},
                    backgroundColor: 'rgba(11, 107, 80, 0.85)',
                    hoverBackgroundColor: '#084f3b',
                    borderRadius: 6,
                    maxBarThickness: 42
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { display: false },
                    tooltip: { callbacks: { label: function (ctx) { return money(ctx.parsed.y); } } }
                },
                scales: {
                    x: { grid: { display: false } },
                    y: {
                        beginAtZero: true,
                        grid: { color: '#dde5e1' },
                        ticks: { callback: function (v) { return v === 0 ? '0' : (v / 1e6).toLocaleString('vi-VN') + ' tr'; } }
                    }
                }
            }
        });

        new Chart(document.getElementById('categoryChart'), {
            type: 'doughnut',
            data: {
                labels: ${categoryLabels},
                datasets: [{
                    data: ${categoryValues},
                    backgroundColor: ['#0b6b50', '#f59e0b', '#10b981', '#ef4444', '#4c7a8c', '#a3c76d', '#5a6a63'],
                    borderColor: '#fff',
                    borderWidth: 2
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                cutout: '62%',
                plugins: {
                    legend: { position: 'right', labels: { boxWidth: 12, padding: 14 } },
                    tooltip: { callbacks: { label: function (ctx) { return ' ' + ctx.label + ': ' + ctx.parsed + ' xe'; } } }
                }
            }
        });
    })();
</script>

<div class="grid-2">
    <div class="card">
        <div class="card-title">
            <span>Lịch hẹn mới chờ xác nhận</span>
            <a class="btn btn-sm btn-outline" href="${pageContext.request.contextPath}/admin/appointments?status=PENDING">Xử lý ngay <svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg></a>
        </div>
        <c:choose>
            <c:when test="${empty pendingAppointments}">
                <p class="page-subtitle">Tuyệt vời! Không có lịch hẹn nào đang tồn đọng.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead>
                            <tr><th>Mã</th><th>Khách hàng / Biển số</th><th>Thời gian hẹn</th></tr>
                        </thead>
                        <tbody>
                            <c:forEach var="a" items="${pendingAppointments}">
                                <tr>
                                    <td><strong>${a.appointmentCode}</strong></td>
                                    <td>
                                        <strong>${a.customerName}</strong><br>
                                        <span class="license-plate" style="font-size:0.78rem;padding:1px 6px;margin-top:3px;">${a.licensePlate}</span>
                                    </td>
                                    <td>
                                        <strong><fmt:formatDate value="${a.appointmentDate}" pattern="dd/MM/yyyy"/></strong><br>
                                        <span class="spec-pill">${a.timeSlot}</span>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="card">
        <div class="card-title">
            <span>Cảnh báo phụ tùng sắp hết kho</span>
            <a class="btn btn-sm btn-outline" href="${pageContext.request.contextPath}/admin/parts">Nhập kho <svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg></a>
        </div>
        <c:choose>
            <c:when test="${empty lowStockParts}">
                <p class="page-subtitle">Tất cả phụ tùng đều đang có tồn kho an toàn.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead>
                            <tr><th>Mã</th><th>Tên phụ tùng</th><th class="text-center">Tồn / Tối thiểu</th></tr>
                        </thead>
                        <tbody>
                            <c:forEach var="p" items="${lowStockParts}">
                                <tr>
                                    <td><strong>${p.partCode}</strong></td>
                                    <td><strong>${p.name}</strong><br><small style="color:#5a6a63;">${p.brand}</small></td>
                                    <td class="text-center">
                                        <span class="badge badge-LOW">${p.stockQuantity} / ${p.minStock} ${p.unit}</span>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<div class="grid-2">
    <div class="card">
        <div class="card-title"><span>Điểm đánh giá kỹ thuật viên</span><span class="stars">${ratingAverage} ★ <small>(${ratingCount} đánh giá)</small></span></div>
        <c:forEach var="mr" items="${mechanicRatings}">
            <div class="rating-row">
                <span><c:out value="${mr.mechanicName}"/></span>
                <div class="km-bar"><i style="width:${mr.percent}%;background:#f59e0b;"></i></div>
                <strong>${mr.reviewCount > 0 ? mr.averageRating : '–'}</strong>
            </div>
        </c:forEach>
    </div>
    <div class="card">
        <div class="card-title">Đánh giá mới nhất</div>
        <c:if test="${empty recentReviews}"><p class="page-subtitle">Chưa có đánh giá nào từ khách hàng.</p></c:if>
        <c:forEach var="rv" items="${recentReviews}">
            <div class="review-box"><span class="stars">${rv.stars}</span> <strong><c:out value="${rv.customerName}"/></strong> · ${rv.orderCode}
                <c:if test="${not empty rv.comment}"><div class="health-note"><c:out value="${rv.comment}"/></div></c:if>
            </div>
        </c:forEach>
    </div>
</div>

<div class="card">
    <div class="card-title">
        <span>Phiếu sửa chữa gần đây trong xưởng</span>
        <a class="btn btn-sm btn-outline" href="${pageContext.request.contextPath}/admin/orders">Xem toàn bộ <svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg></a>
    </div>
    <div class="table-wrap">
        <table>
            <thead>
                <tr>
                    <th>Mã phiếu</th>
                    <th>Khách hàng</th>
                    <th>Biển số</th>
                    <th>Kỹ thuật viên</th>
                    <th>Trạng thái</th>
                    <th class="text-right">Tổng tiền</th>
                    <th class="text-right">Chi tiết</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="o" items="${recentOrders}" end="7">
                    <tr>
                        <td><strong>${o.orderCode}</strong></td>
                        <td>${o.customerName}</td>
                        <td><span class="license-plate" style="font-size:0.8rem;padding:2px 7px;">${o.licensePlate}</span></td>
                        <td>${not empty o.mechanicName ? o.mechanicName : '-'}</td>
                        <td><span class="badge badge-${o.status}">${o.statusLabel}</span></td>
                        <td class="text-right"><strong><fmt:formatNumber value="${o.totalAmount}" type="number" groupingUsed="true"/> đ</strong></td>
                        <td class="text-right">
                            <a class="btn btn-sm btn-primary" href="${pageContext.request.contextPath}/admin/order-detail?id=${o.id}">Mở</a>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
