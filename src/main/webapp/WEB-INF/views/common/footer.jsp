<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
</main>
<footer class="footer">
    <div class="footer-inner">
        <div>
            <strong style="color:#f6f9f7;">AUTOGARAGE PRO</strong> — Hệ thống Quản lý Gara Ô tô &amp; Đặt lịch Sửa chữa
        </div>
        <div>
            &copy; 2026 Đồ án Phát triển ứng dụng với Java (MVC JSP/Servlet + JSTL + JDBC MySQL)
        </div>
    </div>
</footer>

<%-- ===================== CHATBOT TU VAN (Gemini AI) ===================== --%>
<div id="agChat" class="ag-chat no-print"
     data-endpoint="${pageContext.request.contextPath}/chatbot"
     data-user="${not empty sessionScope.currentUser ? sessionScope.currentUser.id : 'guest'}">
    <section class="ag-chat-panel" role="dialog" aria-label="Trợ lý AutoGarage" aria-hidden="true">
        <header class="ag-chat-head">
            <div class="ag-chat-avatar" aria-hidden="true">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 8V4H8"/><rect x="4" y="8" width="16" height="12" rx="3"/><path d="M2 14h2M20 14h2M9 13v2M15 13v2"/></svg>
            </div>
            <div class="ag-chat-title">
                <strong>Trợ lý AutoGarage</strong>
                <span><i class="ag-dot"></i><span class="ag-chat-mode">Trực tuyến</span></span>
            </div>
            <button type="button" class="ag-icon-btn ag-chat-reset" title="Cuộc trò chuyện mới" aria-label="Cuộc trò chuyện mới">
                <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 12a9 9 0 1 0 3-6.7L3 8"/><path d="M3 3v5h5"/></svg>
            </button>
            <button type="button" class="ag-icon-btn ag-chat-close" title="Đóng" aria-label="Đóng">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M18 6 6 18M6 6l12 12"/></svg>
            </button>
        </header>

        <div class="ag-chat-body" aria-live="polite">
            <div class="ag-msg ag-msg-bot ag-welcome">
                <div class="ag-bubble">
                    <p>Xin chào<c:if test="${not empty sessionScope.currentUser}"> <strong><c:out value="${sessionScope.currentUser.fullName}"/></strong></c:if> 👋</p>
                    <p>Em là trợ lý ảo của AutoGarage PRO. Em có thể báo giá, tư vấn triệu chứng xe, hướng dẫn đặt lịch<c:if test="${sessionScope.currentUser.role == 'CUSTOMER'}"> và tra cứu lịch hẹn của anh/chị</c:if>.</p>
                </div>
            </div>
            <div class="ag-chat-chips">
                <button type="button" data-q="Cho em xem bảng giá dịch vụ">Bảng giá dịch vụ</button>
                <button type="button" data-q="Phanh xe kêu ken két khi đạp thì bị gì?">Phanh kêu ken két</button>
                <button type="button" data-q="Điều hòa ô tô không mát phải làm sao?">Điều hòa không mát</button>
                <button type="button" data-q="Hướng dẫn đặt lịch sửa xe">Cách đặt lịch</button>
                <c:if test="${sessionScope.currentUser.role == 'CUSTOMER'}">
                    <button type="button" data-q="Lịch hẹn của tôi thế nào rồi?">Lịch hẹn của tôi</button>
                </c:if>
                <button type="button" data-q="Gara làm việc mấy giờ, ở đâu?">Giờ làm việc &amp; địa chỉ</button>
            </div>
        </div>

        <form class="ag-chat-form" autocomplete="off">
            <textarea rows="1" maxlength="800" placeholder="Nhập câu hỏi về xe, dịch vụ, giá..." aria-label="Nội dung tin nhắn"></textarea>
            <button type="submit" class="ag-send" aria-label="Gửi">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 2 11 13"/><path d="M22 2 15 22l-4-9-9-4 20-7z"/></svg>
            </button>
        </form>
        <div class="ag-chat-foot">AI có thể nhầm lẫn — giá chính xác do gara xác nhận khi kiểm tra xe.</div>
    </section>

    <button type="button" class="ag-chat-toggle" aria-expanded="false" aria-label="Mở trợ lý tư vấn">
        <svg class="ag-ico-open" width="26" height="26" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/><path d="M8 10h.01M12 10h.01M16 10h.01"/></svg>
        <svg class="ag-ico-close" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round"><path d="M18 6 6 18M6 6l12 12"/></svg>
    </button>
</div>

<script src="${pageContext.request.contextPath}/assets/js/app.js?v=${applicationScope.assetVersion}"></script>
<script src="${pageContext.request.contextPath}/assets/js/chatbot.js?v=${applicationScope.assetVersion}"></script>
<script>
    if ('serviceWorker' in navigator) {
        window.addEventListener('load', function () {
            navigator.serviceWorker.register('${pageContext.request.contextPath}/sw.js').catch(function () {});
        });
    }
</script>
</body>
</html>
