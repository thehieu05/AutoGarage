package controller;

import dal.ReviewDAO;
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
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Map;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        InvoiceDAO invoiceDAO = new InvoiceDAO();
        AppointmentDAO appointmentDAO = new AppointmentDAO();
        RepairOrderDAO repairOrderDAO = new RepairOrderDAO();
        PartDAO partDAO = new PartDAO();
        ReviewDAO reviewDAO = new ReviewDAO();
        try {
            request.setAttribute("stats", invoiceDAO.getDashboardStats());
            request.setAttribute("pendingAppointments", appointmentDAO.getAll("PENDING"));
            request.setAttribute("recentOrders", repairOrderDAO.getAll("ALL"));
            request.setAttribute("lowStockParts", partDAO.getLowStock());
            // Danh gia sao: diem trung binh tung KTV + danh gia moi nhat
            try {
                request.setAttribute("mechanicRatings", reviewDAO.getRatingsByMechanic());
                request.setAttribute("recentReviews", reviewDAO.getRecent(4));
                double[] overall = reviewDAO.getOverall();
                request.setAttribute("ratingAverage", overall[0]);
                request.setAttribute("ratingCount", (int) overall[1]);
            } catch (RuntimeException e) {
                request.setAttribute("ratingAverage", 0);
                request.setAttribute("ratingCount", 0);
            }

            // Du lieu bieu do Chart.js: doanh thu 6 thang gan nhat + so luot xe theo nhom dich vu
            Map<String, BigDecimal> revenue = invoiceDAO.getRevenueLastMonths(6);
            Map<String, Integer> byCategory = repairOrderDAO.countOrdersByServiceCategory();
            request.setAttribute("revenueLabels", toJsonStrings(revenue.keySet()));
            request.setAttribute("revenueValues", toJsonNumbers(revenue.values()));
            request.setAttribute("categoryLabels", toJsonStrings(byCategory.keySet()));
            request.setAttribute("categoryValues", toJsonNumbers(byCategory.values()));
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi tải dữ liệu tổng quan: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
    }

    private static String toJsonStrings(Collection<String> items) {
        StringBuilder sb = new StringBuilder("[");
        for (String item : items) {
            if (sb.length() > 1) {
                sb.append(',');
            }
            sb.append('"').append(item.replace("\\", "\\\\").replace("\"", "\\\"")
                    .replace("<", "\\u003c")).append('"');
        }
        return sb.append(']').toString();
    }

    private static String toJsonNumbers(Collection<? extends Number> items) {
        StringBuilder sb = new StringBuilder("[");
        for (Number n : items) {
            if (sb.length() > 1) {
                sb.append(',');
            }
            sb.append(n instanceof BigDecimal ? ((BigDecimal) n).toPlainString() : String.valueOf(n));
        }
        return sb.append(']').toString();
    }
}
