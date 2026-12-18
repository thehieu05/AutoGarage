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
import java.sql.SQLException;

@WebServlet("/customer/history")
public class CustomerHistoryServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final RepairOrderDAO repairOrderDAO = new RepairOrderDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("currentUser");
        String orderIdStr = request.getParameter("orderId");

        try {
            if (orderIdStr != null && !orderIdStr.isEmpty()) {
                int orderId = Integer.parseInt(orderIdStr);
                RepairOrder detail = repairOrderDAO.findByIdWithDetails(orderId);
                if (detail != null && detail.getCustomerId() == user.getId()) {
                    request.setAttribute("selectedOrder", detail);
                    Invoice inv = invoiceDAO.findByRepairOrderId(orderId);
                    request.setAttribute("selectedInvoice", inv);
                }
            }
            request.setAttribute("orders", repairOrderDAO.findByCustomerId(user.getId()));
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi tải lịch sử sửa chữa: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/customer/history.jsp").forward(request, response);
    }
}
