<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="tieuDeTrang" value="Đăng nhập" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="auth-split">
    <div class="auth-banner auth-banner-photo">
        <div>
            <div class="hero-eyebrow" style="margin-bottom:16px;">
                <span class="status-dot"></span> AUTOGARAGE PRO SYSTEM
            </div>
            <h2 style="font-size:1.85rem;font-weight:800;line-height:1.25;margin-bottom:14px;">
                Chào mừng trở lại xưởng dịch vụ số hóa
            </h2>
            <p style="color:#c3cfca;font-size:0.93rem;">
                Quản lý toàn diện lịch hẹn, tiếp nhận xe, điều phối kỹ thuật viên, kho phụ tùng và hóa đơn thanh toán trên một nền tảng duy nhất.
            </p>
        </div>

        <div style="margin-top:32px;padding-top:20px;border-top:1px solid rgba(255,255,255,0.12);font-size:0.85rem;color:#c3cfca;">
            <div style="margin-bottom:8px;">&#10004; Đặt lịch bảo dưỡng &amp; kiểm tra khung giờ trống tự động</div>
            <div style="margin-bottom:8px;">&#10004; Cập nhật trạng thái sửa chữa &amp; trừ kho phụ tùng theo thời gian thực</div>
            <div>&#10004; Xuất &amp; in hóa đơn thanh toán chuẩn A4 chuyên nghiệp</div>
        </div>
    </div>

    <div class="auth-form-pane">
        <h1 style="font-size:1.55rem;font-weight:800;margin-bottom:6px;">Đăng nhập hệ thống</h1>
        <p class="page-subtitle" style="margin-bottom:24px;">Sử dụng tài khoản Khách hàng, Kỹ thuật viên hoặc Quản trị viên</p>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <div class="form-group">
                <label for="username">Tên đăng nhập</label>
                <input id="username" class="form-control" type="text" name="username" value="${tenDangNhap}" placeholder="Nhập tên đăng nhập..." required autofocus>
            </div>
            <div class="form-group">
                <label for="password">Mật khẩu</label>
                <input id="password" class="form-control" type="password" name="password" placeholder="Nhập mật khẩu..." required>
            </div>
            <button type="submit" class="btn btn-primary" style="width:100%;padding:12px;font-size:0.96rem;margin-top:4px;">
                Đăng nhập ngay <svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg>
            </button>
        </form>

        <p style="margin-top:18px;text-align:center;font-size:0.89rem;color:#5a6a63;">
            Bạn là khách hàng mới?
            <a href="${pageContext.request.contextPath}/register" style="font-weight:700;">Đăng ký tài khoản miễn phí</a>
        </p>

        <div style="margin-top:24px;padding:16px;background:#f6f9f7;border:1px dashed #c3cfca;border-radius:12px;">
            <div style="font-size:0.78rem;font-weight:800;color:#465750;text-transform:uppercase;">
                Điền nhanh tài khoản Demo (1-Click):
            </div>
            <div class="demo-pills">
                <button type="button" class="demo-pill" data-demo-user="admin" data-demo-pass="admin123">
                    Admin (admin)
                </button>
                <button type="button" class="demo-pill" data-demo-user="tho1" data-demo-pass="123456">
                    Kỹ thuật viên (tho1)
                </button>
                <button type="button" class="demo-pill" data-demo-user="khach1" data-demo-pass="123456">
                    Khách hàng (khach1)
                </button>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
