<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="tieuDeTrang" value="Đăng ký tài khoản" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="auth-split" style="max-width:1020px;">
    <div class="auth-banner auth-banner-photo">
        <div>
            <div class="hero-eyebrow" style="margin-bottom:16px;">
                <span class="status-dot"></span> THÀNH VIÊN AUTOGARAGE
            </div>
            <h2 style="font-size:1.8rem;font-weight:800;line-height:1.25;margin-bottom:14px;">
                Tạo tài khoản Khách hàng chỉ trong 1 phút
            </h2>
            <p style="color:#c3cfca;font-size:0.92rem;">
                Lưu trữ danh sách phương tiện cá nhân, chủ động chọn khung giờ bảo dưỡng và tra cứu toàn bộ lịch sử sửa chữa xe bất cứ lúc nào.
            </p>
        </div>
        <div style="margin-top:32px;padding-top:20px;border-top:1px solid rgba(255,255,255,0.12);font-size:0.84rem;color:#c3cfca;">
            Đã có tài khoản thành viên?
            <div style="margin-top:10px;">
                <a class="btn btn-sm btn-ghost-dark" href="${pageContext.request.contextPath}/login"><svg class="ico" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M19 12H5M11 18l-6-6 6-6"/></svg> Quay lại Đăng nhập</a>
            </div>
        </div>
    </div>

    <div class="auth-form-pane">
        <h1 style="font-size:1.5rem;font-weight:800;margin-bottom:6px;">Đăng ký tài khoản mới</h1>
        <p class="page-subtitle" style="margin-bottom:20px;">Vui lòng điền thông tin liên hệ chính xác để Gara xác nhận lịch hẹn</p>

        <form method="post" action="${pageContext.request.contextPath}/register">
            <div class="form-grid">
                <div class="form-group">
                    <label>Tên đăng nhập *</label>
                    <input class="form-control" type="text" name="username" placeholder="Ít nhất 3 ký tự" required minlength="3">
                </div>
                <div class="form-group">
                    <label>Họ và tên *</label>
                    <input class="form-control" type="text" name="fullName" placeholder="Nguyễn Văn A" required>
                </div>
            </div>
            <div class="form-grid">
                <div class="form-group">
                    <label>Mật khẩu *</label>
                    <input class="form-control" type="password" name="password" placeholder="Tối thiểu 6 ký tự" required minlength="6">
                </div>
                <div class="form-group">
                    <label>Xác nhận mật khẩu *</label>
                    <input class="form-control" type="password" name="confirmPassword" placeholder="Nhập lại mật khẩu" required minlength="6">
                </div>
            </div>
            <div class="form-grid">
                <div class="form-group">
                    <label>Số điện thoại *</label>
                    <input class="form-control" type="text" name="phone" placeholder="09xx xxx xxx" required>
                </div>
                <div class="form-group">
                    <label>Email</label>
                    <input class="form-control" type="email" name="email" placeholder="email@example.com">
                </div>
            </div>
            <div class="form-group">
                <label>Địa chỉ</label>
                <input class="form-control" type="text" name="address" placeholder="Số nhà, đường, phường/xã, thành phố...">
            </div>
            <button type="submit" class="btn btn-primary" style="width:100%;padding:12px;">
                Hoàn tất Đăng ký
            </button>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
