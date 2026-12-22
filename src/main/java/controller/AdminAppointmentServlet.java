package controller;

import dal.AppointmentDAO;
import dal.RepairOrderDAO;
import dal.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/admin/appointments")
public class AdminAppointmentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        AppointmentDAO appointmentDAO = new AppointmentDAO();
        UserDAO userDAO = new UserDAO();
        String status = request.getParameter("status");
        if (status == null || status.isEmpty()) {
            status = "ALL";
        }
        try {
            request.setAttribute("statusFilter", status);
            request.setAttribute("appointments", appointmentDAO.getAll(status));
            request.setAttribute("mechanics", userDAO.getByRole("MECHANIC"));
        } catch (RuntimeException e) {
            request.setAttribute("error", "Lỗi tải lịch hẹn: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/appointments.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        AppointmentDAO appointmentDAO = new AppointmentDAO();
        RepairOrderDAO repairOrderDAO = new RepairOrderDAO();
        String action = request.getParameter("action");
        int appointmentId = Integer.parseInt(request.getParameter("appointmentId"));

        try {
            if ("confirm".equals(action)) {
                appointmentDAO.updateStatus(appointmentId, "CONFIRMED");
                request.getSession().setAttribute("flashSuccess", "Đã xác nhận lịch hẹn.");
            } else if ("cancel".equals(action)) {
                appointmentDAO.updateStatus(appointmentId, "CANCELLED");
                request.getSession().setAttribute("flashSuccess", "Đã hủy lịch hẹn.");
            } else if ("checkin".equals(action)) {
                String mechStr = request.getParameter("mechanicId");
                Integer mechanicId = (mechStr != null && !mechStr.isEmpty()) ? Integer.parseInt(mechStr) : null;
                int orderId = repairOrderDAO.createFromAppointment(appointmentId, mechanicId);
                request.getSession().setAttribute("flashSuccess", "Đã tiếp nhận xe và lập phiếu sửa chữa thành công!");
                response.sendRedirect(request.getContextPath() + "/admin/order-detail?id=" + orderId);
                return;
            }
        } catch (Exception e) {
            request.getSession().setAttribute("flashError", "Lỗi xử lý lịch hẹn: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/admin/appointments");
    }
}
