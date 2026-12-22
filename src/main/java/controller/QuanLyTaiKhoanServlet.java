package controller;

import dal.TaiKhoanDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

// quản lý tài khoản
@WebServlet("/admin/users")
public class QuanLyTaiKhoanServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // hiển thị danh sách tài khoản
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
        try {
            request.setAttribute("dsTaiKhoan", taiKhoanDAO.layTatCa());
        } catch (RuntimeException e) {
            request.setAttribute("loi", "Lỗi tải danh sách người dùng: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/taikhoan.jsp").forward(request, response);
    }

    // tạo, khóa, mở tài khoản
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
        String hanhDong = request.getParameter("action");
        try {
            if ("toggle".equals(hanhDong)) {
                int id = Integer.parseInt(request.getParameter("id"));
                boolean hoatDong = "1".equals(request.getParameter("active"));
                taiKhoanDAO.khoaMoTaiKhoan(id, hoatDong);
                request.getSession().setAttribute("thongBao", hoatDong ? "Đã mở khóa tài khoản." : "Đã khóa tài khoản.");
            } else if ("create".equals(hanhDong)) {
                String loi = taiKhoanDAO.quanTriTaoTaiKhoan(
                        request.getParameter("username"),
                        request.getParameter("password"),
                        request.getParameter("fullName"),
                        request.getParameter("phone"),
                        request.getParameter("email"),
                        request.getParameter("address"),
                        request.getParameter("role"));
                if (loi != null) {
                    request.getSession().setAttribute("thongBaoLoi", loi);
                } else {
                    request.getSession().setAttribute("thongBao", "Tạo tài khoản mới thành công!");
                }
            }
        } catch (Exception e) {
            request.getSession().setAttribute("thongBaoLoi", "Lỗi quản lý tài khoản: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/admin/users");
    }
}
