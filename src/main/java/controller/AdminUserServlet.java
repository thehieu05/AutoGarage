package controller;

import dal.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/admin/users")
public class AdminUserServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserDAO userDAO = new UserDAO();
        try {
            request.setAttribute("users", userDAO.getAll());
        } catch (RuntimeException e) {
            request.setAttribute("error", "Lỗi tải danh sách người dùng: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UserDAO userDAO = new UserDAO();
        String action = request.getParameter("action");
        try {
            if ("toggle".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                boolean active = "1".equals(request.getParameter("active"));
                userDAO.toggleActive(id, active);
                request.getSession().setAttribute("flashSuccess", active ? "Đã mở khóa tài khoản." : "Đã khóa tài khoản.");
            } else if ("create".equals(action)) {
                String error = userDAO.createAccountByAdmin(
                        request.getParameter("username"),
                        request.getParameter("password"),
                        request.getParameter("fullName"),
                        request.getParameter("phone"),
                        request.getParameter("email"),
                        request.getParameter("address"),
                        request.getParameter("role"));
                if (error != null) {
                    request.getSession().setAttribute("flashError", error);
                } else {
                    request.getSession().setAttribute("flashSuccess", "Tạo tài khoản mới thành công!");
                }
            }
        } catch (Exception e) {
            request.getSession().setAttribute("flashError", "Lỗi quản lý tài khoản: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/admin/users");
    }
}
