package controller;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.TaiKhoan;

import java.io.IOException;

// kiểm tra đăng nhập và phân quyền
@WebFilter(urlPatterns = {"/admin/*", "/mechanic/*", "/customer/*"})
public class PhanQuyenFilter implements Filter {

    // chặn trang không đúng quyền
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);

        TaiKhoan nguoiDung = (session != null) ? (TaiKhoan) session.getAttribute("nguoiDung") : null;
        if (nguoiDung == null) {
            // nhớ trang đang vào để đăng nhập xong quay lại
            String trangDich = request.getRequestURI().substring(request.getContextPath().length());
            if ("GET".equals(request.getMethod()) && trangDich.startsWith("/customer/")) {
                String thamSo = request.getQueryString();
                request.getSession(true).setAttribute("trangCanVao", trangDich + (thamSo == null ? "" : "?" + thamSo));
            }
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String uri = request.getRequestURI();
        String ctx = request.getContextPath();
        String duongDan = uri.substring(ctx.length());
        String quyen = nguoiDung.getQuyen();

        if (duongDan.startsWith("/admin/") && !"ADMIN".equals(quyen)) {
            response.sendRedirect(ctx + "/home");
            return;
        }
        if (duongDan.startsWith("/mechanic/") && !"MECHANIC".equals(quyen) && !"ADMIN".equals(quyen)) {
            response.sendRedirect(ctx + "/home");
            return;
        }
        if (duongDan.startsWith("/customer/") && !"CUSTOMER".equals(quyen)) {
            response.sendRedirect(ctx + "/home");
            return;
        }

        chain.doFilter(request, response);
    }
}
