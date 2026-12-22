<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<fmt:setLocale value="vi_VN" scope="request"/>
<%-- Doi so phien ban moi lan sua CSS/JS de trinh duyet tai file moi (khong dung ban cu trong cache) --%>
<c:set var="assetVersion" value="3.0" scope="application"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${not empty pageTitle ? pageTitle : 'AutoGarage PRO'} — Quản lý Gara Ô tô</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700;800&family=Saira:wdth,wght@75..100,500..800&display=swap" rel="stylesheet">
    <meta name="theme-color" content="#08110e">
    <meta name="description" content="AutoGarage PRO – đặt lịch bảo dưỡng, sửa chữa ô tô trực tuyến, theo dõi tiến độ và hóa đơn minh bạch.">
    <link rel="icon" type="image/svg+xml" href="${pageContext.request.contextPath}/assets/icons/icon.svg">
    <link rel="icon" type="image/png" sizes="192x192" href="${pageContext.request.contextPath}/assets/icons/icon-192.png">
    <link rel="apple-touch-icon" href="${pageContext.request.contextPath}/assets/icons/icon-192.png">
    <link rel="manifest" href="${pageContext.request.contextPath}/manifest.webmanifest">
    <meta name="apple-mobile-web-app-capable" content="yes">
    <meta name="apple-mobile-web-app-title" content="AutoGarage">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css?v=${applicationScope.assetVersion}">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/theme.css?v=${applicationScope.assetVersion}">
</head>
<body class="${sessionScope.currentUser.role == 'ADMIN' || sessionScope.currentUser.role == 'MECHANIC' ? 'staff' : 'guest'} ${pageTitle == 'Trang chủ' ? 'home' : ''}">
<%-- Bo icon dung chung cho menu --%>
<svg width="0" height="0" style="position:absolute" aria-hidden="true">
    <symbol id="i-home" viewBox="0 0 24 24"><path d="M3 11 12 4l9 7M5 10v10h5v-6h4v6h5V10"/></symbol>
    <symbol id="i-calendar" viewBox="0 0 24 24"><rect x="3" y="5" width="18" height="16" rx="2"/><path d="M3 10h18M8 3v4M16 3v4"/></symbol>
    <symbol id="i-plus" viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"/><path d="M12 8v8M8 12h8"/></symbol>
    <symbol id="i-car" viewBox="0 0 24 24"><path d="M4 16v-4l2-5h12l2 5v4zM4 12h16M6 16v3M18 16v3"/></symbol>
    <symbol id="i-history" viewBox="0 0 24 24"><path d="M4 12a8 8 0 1 0 3-6.2L4 8M4 3v5h5M12 8v4l3 2"/></symbol>
    <symbol id="i-gauge" viewBox="0 0 24 24"><path d="M4 18a9 9 0 1 1 16 0M12 14l4-5"/><circle cx="12" cy="14" r="1.5"/></symbol>
    <symbol id="i-wrench" viewBox="0 0 24 24"><path d="M15 6a4 4 0 0 0-5 5l-7 7 3 3 7-7a4 4 0 0 0 5-5l-3 3-3-3z"/></symbol>
    <symbol id="i-list" viewBox="0 0 24 24"><path d="M9 6h11M9 12h11M9 18h11M4 6h.01M4 12h.01M4 18h.01"/></symbol>
    <symbol id="i-box" viewBox="0 0 24 24"><path d="M3 8l9-5 9 5v8l-9 5-9-5zM3 8l9 5 9-5M12 13v8"/></symbol>
    <symbol id="i-receipt" viewBox="0 0 24 24"><path d="M6 3h12v18l-3-2-3 2-3-2-3 2zM9 8h6M9 12h6"/></symbol>
    <symbol id="i-users" viewBox="0 0 24 24"><circle cx="9" cy="8" r="4"/><path d="M2 21c0-4 3-6 7-6s7 2 7 6M16 4a4 4 0 0 1 0 8M18 15c3 .7 4 3 4 6"/></symbol>
</svg>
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
        <a href="${pageContext.request.contextPath}/home"><svg class="nico" aria-hidden="true"><use href="#i-home"/></svg>Trang chủ</a>

        <c:if test="${sessionScope.currentUser.role == 'CUSTOMER'}">
            <a href="${pageContext.request.contextPath}/customer/booking"><svg class="nico" aria-hidden="true"><use href="#i-plus"/></svg>Đặt lịch</a>
            <a href="${pageContext.request.contextPath}/customer/appointments"><svg class="nico" aria-hidden="true"><use href="#i-calendar"/></svg>Lịch hẹn</a>
            <a href="${pageContext.request.contextPath}/customer/vehicles"><svg class="nico" aria-hidden="true"><use href="#i-car"/></svg>Xe của tôi</a>
            <a href="${pageContext.request.contextPath}/customer/history"><svg class="nico" aria-hidden="true"><use href="#i-history"/></svg>Lịch sử</a>
        </c:if>

        <c:if test="${sessionScope.currentUser.role == 'MECHANIC'}">
            <a href="${pageContext.request.contextPath}/mechanic/orders"><svg class="nico" aria-hidden="true"><use href="#i-wrench"/></svg>Phiếu được giao</a>
        </c:if>

        <c:if test="${sessionScope.currentUser.role == 'ADMIN'}">
            <a href="${pageContext.request.contextPath}/admin/dashboard"><svg class="nico" aria-hidden="true"><use href="#i-gauge"/></svg>Dashboard</a>
            <a href="${pageContext.request.contextPath}/admin/appointments"><svg class="nico" aria-hidden="true"><use href="#i-calendar"/></svg>Lịch hẹn</a>
            <a href="${pageContext.request.contextPath}/admin/orders"><svg class="nico" aria-hidden="true"><use href="#i-wrench"/></svg>Phiếu sửa</a>
            <a href="${pageContext.request.contextPath}/admin/services"><svg class="nico" aria-hidden="true"><use href="#i-list"/></svg>Dịch vụ</a>
            <a href="${pageContext.request.contextPath}/admin/parts"><svg class="nico" aria-hidden="true"><use href="#i-box"/></svg>Kho phụ tùng</a>
            <a href="${pageContext.request.contextPath}/admin/invoices"><svg class="nico" aria-hidden="true"><use href="#i-receipt"/></svg>Hóa đơn</a>
            <a href="${pageContext.request.contextPath}/admin/users"><svg class="nico" aria-hidden="true"><use href="#i-users"/></svg>Tài khoản</a>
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
