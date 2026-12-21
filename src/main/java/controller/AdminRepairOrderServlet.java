package controller;

import dal.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Invoice;
import model.RepairOrder;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet(urlPatterns = {"/admin/orders", "/admin/order-detail"})
public class AdminRepairOrderServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final RepairOrderDAO repairOrderDAO = new RepairOrderDAO();
    private final UserDAO userDAO = new UserDAO();
    private final VehicleDAO vehicleDAO = new VehicleDAO();
    private final ServiceDAO serviceDAO = new ServiceDAO();
    private final PartDAO partDAO = new PartDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        try {
            if ("/admin/order-detail".equals(path)) {
                int orderId = Integer.parseInt(request.getParameter("id"));
                RepairOrder order = repairOrderDAO.findByIdWithDetails(orderId);
                if (order == null) {
                    response.sendRedirect(request.getContextPath() + "/admin/orders");
                    return;
                }
                Invoice invoice = invoiceDAO.findByRepairOrderId(orderId);
                request.setAttribute("order", order);
                request.setAttribute("invoice", invoice);
                request.setAttribute("qrUrl", PaymentQr.imageUrl(order.getTotalAmount(), order.getOrderCode()));
                request.setAttribute("qrBase", PaymentQr.baseUrl(order.getOrderCode()));
                request.setAttribute("bankId", PaymentQr.BANK_ID);
                request.setAttribute("bankAccountNo", PaymentQr.ACCOUNT_NO);
                request.setAttribute("bankAccountName", PaymentQr.ACCOUNT_NAME);
                request.setAttribute("mechanics", userDAO.findByRole("MECHANIC"));
                request.setAttribute("allServices", serviceDAO.findAllActive());
                request.setAttribute("allParts", partDAO.findAll());
                request.getRequestDispatcher("/WEB-INF/views/admin/repair-order-detail.jsp").forward(request, response);
            } else {
                String status = request.getParameter("status");
                if (status == null || !java.util.Set.of("ALL", "RECEIVED", "DIAGNOSING", "REPAIRING", "COMPLETED", "PAID")
                        .contains(status)) {
                    status = "ALL"; // chi chap nhan trang thai hop le (tranh chen ma vao trang)
                }
                String q = PageHelper.keyword(request);
                int total = repairOrderDAO.countSearch(status, q);
                int page = Math.min(PageHelper.requestedPage(request), PageHelper.totalPages(total));
                request.setAttribute("statusFilter", status);
                request.setAttribute("q", q);
                request.setAttribute("orders",
                        repairOrderDAO.search(status, q, PageHelper.offset(page), PageHelper.PAGE_SIZE));
                PageHelper.apply(request, page, total, request.getContextPath() + "/admin/orders?status="
                        + PageHelper.encode(status) + "&q=" + PageHelper.encode(q));
                request.setAttribute("vehicles", vehicleDAO.findAll());
                request.setAttribute("mechanics", userDAO.findByRole("MECHANIC"));
                request.getRequestDispatcher("/WEB-INF/views/admin/repair-orders.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi tải phiếu sửa chữa: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/admin/repair-orders.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("createWalkIn".equals(action)) {
                int vehicleId = Integer.parseInt(request.getParameter("vehicleId"));
                String mechStr = request.getParameter("mechanicId");
                Integer mechanicId = (mechStr != null && !mechStr.isEmpty()) ? Integer.parseInt(mechStr) : null;
                String diagnosis = request.getParameter("diagnosis");
                int newId = repairOrderDAO.createWalkInOrder(vehicleId, mechanicId, diagnosis);
                request.getSession().setAttribute("flashSuccess", "Tạo phiếu sửa chữa mới thành công!");
                response.sendRedirect(request.getContextPath() + "/admin/order-detail?id=" + newId);
                return;
            }

            int orderId = Integer.parseInt(request.getParameter("orderId"));
            String error = null;

            if ("updateProgress".equals(action)) {
                String mechStr = request.getParameter("mechanicId");
                Integer mechanicId = (mechStr != null && !mechStr.isEmpty()) ? Integer.parseInt(mechStr) : null;
                String diagnosis = request.getParameter("diagnosis");
                String status = request.getParameter("status");
                error = repairOrderDAO.updateProgress(orderId, mechanicId, diagnosis, status);
                if (error == null) {
                    request.getSession().setAttribute("flashSuccess", "Đã cập nhật phiếu sửa chữa.");
                }
            } else if ("addService".equals(action)) {
                int serviceId = Integer.parseInt(request.getParameter("serviceId"));
                int qty = Integer.parseInt(request.getParameter("quantity"));
                error = repairOrderDAO.addService(orderId, serviceId, qty);
                if (error == null) {
                    request.getSession().setAttribute("flashSuccess", "Đã thêm dịch vụ vào phiếu.");
                }
            } else if ("removeService".equals(action)) {
                int itemId = Integer.parseInt(request.getParameter("itemId"));
                error = repairOrderDAO.removeService(itemId, orderId);
                if (error == null) {
                    request.getSession().setAttribute("flashSuccess", "Đã xóa dịch vụ.");
                }
            } else if ("addPart".equals(action)) {
                int partId = Integer.parseInt(request.getParameter("partId"));
                int qty = Integer.parseInt(request.getParameter("quantity"));
                error = repairOrderDAO.addPart(orderId, partId, qty);
                if (error == null) {
                    request.getSession().setAttribute("flashSuccess", "Đã xuất phụ tùng và cập nhật tồn kho.");
                }
            } else if ("removePart".equals(action)) {
                int itemId = Integer.parseInt(request.getParameter("itemId"));
                error = repairOrderDAO.removePart(itemId, orderId);
                if (error == null) {
                    request.getSession().setAttribute("flashSuccess", "Đã hoàn trả phụ tùng về kho.");
                }
            }

            if (error != null) {
                request.getSession().setAttribute("flashError", error);
            }
            response.sendRedirect(request.getContextPath() + "/admin/order-detail?id=" + orderId);
        } catch (Exception e) {
            request.getSession().setAttribute("flashError", "Lỗi xử lý: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/orders");
        }
    }
}
