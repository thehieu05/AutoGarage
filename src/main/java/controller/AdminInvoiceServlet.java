package controller;

import dal.InvoiceDAO;
import dal.RepairOrderDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Invoice;
import model.RepairOrder;
import model.User;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

@WebServlet(urlPatterns = {"/admin/invoices", "/admin/invoice-print"})
public class AdminInvoiceServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final RepairOrderDAO repairOrderDAO = new RepairOrderDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        try {
            if ("/admin/invoice-print".equals(path)) {
                int id = Integer.parseInt(request.getParameter("id"));
                Invoice invoice = invoiceDAO.findById(id);
                if (invoice == null) {
                    response.sendRedirect(request.getContextPath() + "/admin/invoices");
                    return;
                }
                RepairOrder order = repairOrderDAO.findByIdWithDetails(invoice.getRepairOrderId());
                request.setAttribute("invoice", invoice);
                request.setAttribute("order", order);
                request.getRequestDispatcher("/WEB-INF/views/admin/invoice-print.jsp").forward(request, response);
            } else {
                request.setAttribute("invoices", invoiceDAO.findAll());
                request.setAttribute("stats", invoiceDAO.getDashboardStats());
                request.getRequestDispatcher("/WEB-INF/views/admin/invoices.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi tải hóa đơn: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/admin/invoices.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User admin = (User) request.getSession().getAttribute("currentUser");
        try {
            int orderId = Integer.parseInt(request.getParameter("orderId"));
            String paymentMethod = request.getParameter("paymentMethod");
            String discountStr = request.getParameter("discount");
            BigDecimal discount = (discountStr != null && !discountStr.trim().isEmpty())
                    ? new BigDecimal(discountStr.trim()) : BigDecimal.ZERO;

            int invoiceId = invoiceDAO.payAndCreateInvoice(orderId, paymentMethod, discount, admin.getId());
            request.getSession().setAttribute("flashSuccess", "Thanh toán và xuất hóa đơn thành công!");
            response.sendRedirect(request.getContextPath() + "/admin/invoice-print?id=" + invoiceId);
        } catch (Exception e) {
            request.getSession().setAttribute("flashError", "Lỗi lập hóa đơn: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/orders");
        }
    }
}
