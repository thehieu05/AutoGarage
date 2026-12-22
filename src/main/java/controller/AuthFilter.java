package controller;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;

import java.io.IOException;

@WebFilter(urlPatterns = {"/admin/*", "/mechanic/*", "/customer/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);

        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;
        if (currentUser == null) {
            // Khach bam "Dat lich" tu chatbot khi chua dang nhap: nho lai trang de dang nhap xong quay ve dung cho
            String target = request.getRequestURI().substring(request.getContextPath().length());
            if ("GET".equals(request.getMethod()) && target.startsWith("/customer/")) {
                String query = request.getQueryString();
                request.getSession(true).setAttribute("afterLogin", target + (query == null ? "" : "?" + query));
            }
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String uri = request.getRequestURI();
        String ctx = request.getContextPath();
        String path = uri.substring(ctx.length());
        String role = currentUser.getRole();

        if (path.startsWith("/admin/") && !"ADMIN".equals(role)) {
            response.sendRedirect(ctx + "/home");
            return;
        }
        if (path.startsWith("/mechanic/") && !"MECHANIC".equals(role) && !"ADMIN".equals(role)) {
            response.sendRedirect(ctx + "/home");
            return;
        }
        if (path.startsWith("/customer/") && !"CUSTOMER".equals(role)) {
            response.sendRedirect(ctx + "/home");
            return;
        }

        chain.doFilter(request, response);
    }
}
