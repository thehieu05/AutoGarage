<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<fmt:setLocale value="vi_VN" scope="request"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${not empty pageTitle ? pageTitle : 'AutoGarage PRO'} — Quản lý Gara Ô tô</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <meta name="theme-color" content="#0f172a">
    <meta name="description" content="AutoGarage PRO – đặt lịch bảo dưỡng, sửa chữa ô tô trực tuyến, theo dõi tiến độ và hóa đơn minh bạch.">
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/assets/icons/icon.svg">
    <link rel="icon" type="image/png" sizes="192x192" href="${pageContext.request.contextPath}/assets/icons/icon-192.png">
    <link rel="apple-touch-icon" href="${pageContext.request.contextPath}/assets/icons/icon-192.png">
    <link rel="manifest" href="${pageContext.request.contextPath}/manifest.webmanifest">
    <meta name="apple-mobile-web-app-capable" content="yes">
    <meta name="apple-mobile-web-app-title" content="AutoGarage">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<nav class="navbar">
    <a class="navbar-brand" href="${pageContext.request.contextPath}/home">
        <span class="brand-icon">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M19 17h2c.6 0 1-.4 1-1v-3c0-.9-.7-1.7-1.5-1.9C18.7 10.6 16 10 16 10s-1.3-1.4-2.2-2.3c-.5-.4-1.1-.7-1.8-.7H5c-.6 0-1.1.4-1.4.9l-1.4 2.9A3.7 3.7 0 0 0 2 12v4c0 .6.4 1 1 1h2"/>
                <circle cx="7" cy="17" r="2"/>
                <path d="M9 17h6"/>
                <circle cx="17" cy="17" r="2"/>
            </svg>
        </span>
        AUTOGARAGE <span class="brand-badge">PRO</span>
    </a>

    <button type="button" id="navToggle" class="nav-toggle" aria-label="Menu">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="18" x2="21" y2="18"/>
        </svg>
    </button>

    <div id="navLinks" class="nav-links">
        <a href="${pageContext.request.contextPath}/home">Trang chủ</a>

        <c:if test="${sessionScope.currentUser.role == 'CUSTOMER'}">
            <a href="${pageContext.request.contextPath}/customer/booking">Đặt lịch</a>
            <a href="${pageContext.request.contextPath}/customer/appointments">Lịch hẹn</a>
            <a href="${pageContext.request.contextPath}/customer/vehicles">Xe của tôi</a>
            <a href="${pageContext.request.contextPath}/customer/history">Lịch sử</a>
        </c:if>

        <c:if test="${sessionScope.currentUser.role == 'MECHANIC'}">
            <a href="${pageContext.request.contextPath}/mechanic/orders">Phiếu được giao</a>
        </c:if>

        <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
            <a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a>
            <a href="${pageContext.request.contextPath}/admin/appointments">Lịch hẹn</a>
            <a href="${pageContext.request.contextPath}/admin/orders">Phiếu sửa</a>
            <a href="${pageContext.request.contextPath}/admin/services">Dịch vụ</a>
            <a href="${pageContext.request.contextPath}/admin/parts">Kho phụ tùng</a>
            <a href="${pageContext.request.contextPath}/admin/invoices">Hóa đơn</a>
            <a href="${pageContext.request.contextPath}/admin/users">Tài khoản</a>
        </c:if>
    </div>

    <div class="nav-user">
        <c:choose>
            <c:when test="${not empty sessionScope.currentUser}">
                <div class="user-chip">
                    <span class="user-avatar">${fn:substring(sessionScope.currentUser.fullName, 0, 1)}</span>
                    <span class="user-meta">
                        <span class="user-name">${sessionScope.currentUser.fullName}</span>
                        <span class="role-pill">${sessionScope.currentUser.roleLabel}</span>
                    </span>
                </div>
                <a class="btn btn-sm btn-ghost-dark" href="${pageContext.request.contextPath}/logout">Thoát</a>
            </c:when>
            <c:otherwise>
                <a class="btn btn-sm btn-ghost-dark" href="${pageContext.request.contextPath}/login">Đăng nhập</a>
                <a class="btn btn-sm btn-accent" href="${pageContext.request.contextPath}/register">Đăng ký</a>
            </c:otherwise>
        </c:choose>
    </div>
</nav>

<main class="container fade-in">
    <c:if test="${not empty sessionScope.flashSuccess}">
        <div class="alert alert-success alert-dismissible">
            <span>&#10004; ${sessionScope.flashSuccess}</span>
        </div>
        <c:remove var="flashSuccess" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.flashError}">
        <div class="alert alert-danger alert-dismissible">
            <span>&#9888; ${sessionScope.flashError}</span>
        </div>
        <c:remove var="flashError" scope="session"/>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger">
            <span>&#9888; ${error}</span>
        </div>
    </c:if>
