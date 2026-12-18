package controller;

import dal.AppointmentDAO;
import dal.InvoiceDAO;
import dal.PartDAO;
import dal.RepairOrderDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final RepairOrderDAO repairOrderDAO = new RepairOrderDAO();
    private final PartDAO partDAO = new PartDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            request.setAttribute("stats", invoiceDAO.getDashboardStats());
            request.setAttribute("pendingAppointments", appointmentDAO.findAll("PENDING"));
            request.setAttribute("recentOrders", repairOrderDAO.findAll("ALL"));
            request.setAttribute("lowStockParts", partDAO.findLowStock());
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi tải dữ liệu tổng quan: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
    }
}
