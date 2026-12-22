<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="tieuDeTrang" value="Quản lý Tài khoản & Nhân sự" scope="request"/>
<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>Quản lý Nhân sự &amp; Khách hàng</h1>
        <p class="page-subtitle">Phân quyền tài khoản Quản trị, Kỹ thuật viên và quản lý danh sách khách hàng</p>
    </div>
    <div class="search-box">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
        </svg>
        <input class="form-control" type="text" data-table-search="usersTable" placeholder="Tìm tên đăng nhập, họ tên, SĐT...">
    </div>
</div>

<div class="card">
    <div class="card-title">Tạo tài khoản mới</div>
    <form method="post" action="${pageContext.request.contextPath}/admin/users">
        <input type="hidden" name="action" value="create">
        <div class="form-grid">
            <div class="form-group">
                <label>Tên đăng nhập *</label>
                <input class="form-control" type="text" name="username" required minlength="3">
            </div>
            <div class="form-group">
                <label>Mật khẩu *</label>
                <input class="form-control" type="password" name="password" required minlength="6">
            </div>
            <div class="form-group">
                <label>Họ và tên *</label>
                <input class="form-control" type="text" name="fullName" required>
            </div>
            <div class="form-group">
                <label>Số điện thoại *</label>
                <input class="form-control" type="text" name="phone" required>
            </div>
            <div class="form-group">
                <label>Email</label>
                <input class="form-control" type="email" name="email">
            </div>
            <div class="form-group">
                <label>Vai trò *</label>
                <select class="form-control" name="role">
                    <option value="MECHANIC">MECHANIC — Kỹ thuật viên</option>
                    <option value="ADMIN">ADMIN — Quản trị / Lễ tân</option>
                    <option value="CUSTOMER">CUSTOMER — Khách hàng</option>
                </select>
            </div>
        </div>
        <div class="form-group">
            <label>Địa chỉ</label>
            <input class="form-control" type="text" name="address">
        </div>
        <button type="submit" class="btn btn-primary">+ Tạo tài khoản</button>
    </form>
</div>

<div class="card">
    <div class="table-wrap">
        <table id="usersTable">
            <thead>
                <tr>
                    <th>Người dùng</th>
                    <th>Tên đăng nhập</th>
                    <th>Liên hệ</th>
                    <th>Vai trò</th>
                    <th>Trạng thái</th>
                    <th class="text-right">Thao tác</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="u" items="${dsTaiKhoan}">
                    <tr>
                        <td>
                            <div style="display:flex;align-items:center;gap:10px;">
                                <span class="user-avatar" style="width:34px;height:34px;font-size:0.85rem;">${fn:substring(u.hoTen, 0, 1)}</span>
                                <div>
                                    <strong>${u.hoTen}</strong><br>
                                    <small style="color:#5a6a63;">${u.diaChi}</small>
                                </div>
                            </div>
                        </td>
                        <td><strong>${u.tenDangNhap}</strong></td>
                        <td>${u.soDienThoai}<br><small style="color:#5a6a63;">${u.email}</small></td>
                        <td><span class="badge badge-ROLE-${u.quyen}">${u.tenQuyen}</span></td>
                        <td>
                            <span class="badge ${u.hoatDong ? 'badge-ACTIVE' : 'badge-INACTIVE'}">
                                ${u.hoatDong ? 'Hoạt động' : 'Đã khóa'}
                            </span>
                        </td>
                        <td class="text-right">
                            <c:if test="${u.id != sessionScope.nguoiDung.id}">
                                <form method="post" action="${pageContext.request.contextPath}/admin/users" style="display:inline;">
                                    <input type="hidden" name="action" value="toggle">
                                    <input type="hidden" name="id" value="${u.id}">
                                    <input type="hidden" name="active" value="${u.hoatDong ? '0' : '1'}">
                                    <button type="submit" class="btn btn-sm ${u.hoatDong ? 'btn-outline' : 'btn-success'}"
                                            style="${u.hoatDong ? 'color:#dc2626;border-color:#fecaca;' : ''}">
                                        ${u.hoatDong ? 'Khóa' : 'Mở khóa'}
                                    </button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
