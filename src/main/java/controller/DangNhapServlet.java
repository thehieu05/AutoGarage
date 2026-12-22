package controller;

import dal.TaiKhoanDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.TaiKhoan;

import java.io.IOException;
import java.sql.SQLException;

// đăng nhập, đăng ký, đăng xuất
@WebServlet(urlPatterns = {"/login", "/register", "/logout"})
public class DangNhapServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // mở trang đăng nhập, đăng ký
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String duongDan = request.getServletPath();
        if ("/logout".equals(duongDan)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }
        if ("/register".equals(duongDan)) {
            request.getRequestDispatcher("/WEB-INF/views/auth/dangky.jsp").forward(request, response);
            return;
        }
        request.getRequestDispatcher("/WEB-INF/views/auth/dangnhap.jsp").forward(request, response);
    }

    // xử lý form đăng nhập, đăng ký
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String duongDan = request.getServletPath();
        if ("/register".equals(duongDan)) {
            xuLyDangKy(request, response);
        } else {
            xuLyDangNhap(request, response);
        }
    }

    // kiểm tra tài khoản và lưu session
    private void xuLyDangNhap(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
        String tenDangNhap = request.getParameter("username");
        String matKhau = request.getParameter("password");
        try {
            TaiKhoan nguoiDung = taiKhoanDAO.dangNhap(tenDangNhap, matKhau);
            if (nguoiDung == null) {
                request.setAttribute("loi", "Sai tên đăng nhập, mật khẩu hoặc tài khoản đã bị khóa.");
                request.setAttribute("tenDangNhap", tenDangNhap);
                request.getRequestDispatcher("/WEB-INF/views/auth/dangnhap.jsp").forward(request, response);
                return;
            }
            HttpSession session = request.getSession(true);
            session.setAttribute("nguoiDung", nguoiDung);

            String ctx = request.getContextPath();
            String trangCanVao = (String) session.getAttribute("trangCanVao");
            session.removeAttribute("trangCanVao");
            if (trangCanVao != null && "CUSTOMER".equals(nguoiDung.getQuyen())) {
                response.sendRedirect(ctx + trangCanVao);
                return;
            }
            if ("ADMIN".equals(nguoiDung.getQuyen())) {
                response.sendRedirect(ctx + "/admin/dashboard");
            } else if ("MECHANIC".equals(nguoiDung.getQuyen())) {
                response.sendRedirect(ctx + "/mechanic/orders");
            } else {
                response.sendRedirect(ctx + "/customer/appointments");
            }
        } catch (SQLException e) {
            request.setAttribute("loi", "Lỗi kết nối CSDL: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/auth/dangnhap.jsp").forward(request, response);
        }
    }

    // tạo tài khoản khách hàng
    private void xuLyDangKy(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();
        String tenDangNhap = request.getParameter("username");
        String matKhau = request.getParameter("password");
        String nhapLaiMatKhau = request.getParameter("confirmPassword");
        String hoTen = request.getParameter("fullName");
        String soDienThoai = request.getParameter("phone");
        String email = request.getParameter("email");
        String diaChi = request.getParameter("address");

        try {
            String loi = taiKhoanDAO.dangKyKhachHang(tenDangNhap, matKhau, nhapLaiMatKhau, hoTen, soDienThoai, email, diaChi);
            if (loi != null) {
                request.setAttribute("loi", loi);
                request.getRequestDispatcher("/WEB-INF/views/auth/dangky.jsp").forward(request, response);
                return;
            }
            request.getSession(true).setAttribute("thongBao", "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");
            response.sendRedirect(request.getContextPath() + "/login");
        } catch (SQLException e) {
            request.setAttribute("loi", "Lỗi CSDL khi đăng ký: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/auth/dangky.jsp").forward(request, response);
        }
    }
}
