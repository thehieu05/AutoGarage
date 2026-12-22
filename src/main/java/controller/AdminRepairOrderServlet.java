package controller;

import dal.ReviewDAO;
import dal.InspectionDAO;
import dal.ApprovalDAO;
import dal.InvoiceDAO;
import dal.PartDAO;
import dal.ServiceDAO;
import dal.VehicleDAO;
import dal.UserDAO;
import dal.RepairOrderDAO;
import dal.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Invoice;
import model.RepairOrder;

import java.io.IOException;

@WebServlet(urlPatterns = {"/admin/orders", "/admin/order-detail"})
public class AdminRepairOrderServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RepairOrderDAO repairOrderDAO = new RepairOrderDAO();
        UserDAO userDAO = new UserDAO();
        VehicleDAO vehicleDAO = new VehicleDAO();
        ServiceDAO serviceDAO = new ServiceDAO();
        PartDAO partDAO = new PartDAO();
        InvoiceDAO invoiceDAO = new InvoiceDAO();
        ApprovalDAO approvalDAO = new ApprovalDAO();
        InspectionDAO inspectionDAO = new InspectionDAO();
        ReviewDAO reviewDAO = new ReviewDAO();
        String path = request.getServletPath();
        try {
            if ("/admin/order-detail".equals(path)) {
                int orderId = Integer.parseInt(request.getParameter("id"));
                RepairOrder order = repairOrderDAO.getByIdWithDetails(orderId);
                if (order == null) {
                    response.sendRedirect(request.getContextPath() + "/admin/orders");
                    return;
                }
                Invoice invoice = invoiceDAO.getByRepairOrderId(orderId);
                request.setAttribute("order", order);
                request.setAttribute("invoice", invoice);
                request.setAttribute("qrUrl", PaymentQr.imageUrl(order.getTotalAmount(), order.getOrderCode()));
                request.setAttribute("qrBase", PaymentQr.baseUrl(order.getOrderCode()));
                request.setAttribute("approvals", approvalDAO.getByOrderId(order.getId()));
                if (inspectionDAO.hasInspection(order.getId())) {
                    request.setAttribute("inspection", inspectionDAO.getByOrderId(order.getId()));
                }
                request.setAttribute("review", reviewDAO.getByOrderId(order.getId()));
                TrackingHelper.apply(request, order.getOrderCode());
                request.setAttribute("bankId", PaymentQr.BANK_ID);
                request.setAttribute("bankAccountNo", PaymentQr.ACCOUNT_NO);
                request.setAttribute("bankAccountName", PaymentQr.ACCOUNT_NAME);
                request.setAttribute("mechanics", userDAO.getByRole("MECHANIC"));
                request.setAttribute("allServices", serviceDAO.getAllActive());
                request.setAttribute("allParts", partDAO.getAll());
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
                request.setAttribute("vehicles", vehicleDAO.getAll());
                request.setAttribute("mechanics", userDAO.getByRole("MECHANIC"));
                request.getRequestDispatcher("/WEB-INF/views/admin/repair-orders.jsp").forward(request, response);
            }
        } catch (RuntimeException e) {
            request.setAttribute("error", "Lỗi tải phiếu sửa chữa: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/admin/repair-orders.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RepairOrderDAO repairOrderDAO = new RepairOrderDAO();
        ApprovalDAO approvalDAO = new ApprovalDAO();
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

            if ("proposeExtra".equals(action)) {
                java.math.BigDecimal cost = new java.math.BigDecimal(request.getParameter("estimatedCost").trim());
                model.User admin = (model.User) request.getSession().getAttribute("currentUser");
                error = approvalDAO.create(orderId, request.getParameter("title"), request.getParameter("reason"), cost, admin.getId());
                if (error == null) {
                    request.getSession().setAttribute("flashSuccess", "Đã gửi đề xuất phát sinh tới khách hàng.");
                }
            } else if ("updateProgress".equals(action)) {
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
