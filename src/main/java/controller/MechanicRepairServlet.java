package controller;

import dal.InspectionDAO;
import dal.ApprovalDAO;
import dal.PartDAO;
import dal.RepairOrderDAO;
import dal.ServiceDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.RepairOrder;
import model.User;

import java.io.IOException;

@WebServlet(urlPatterns = {"/mechanic/orders", "/mechanic/order-detail"})
public class MechanicRepairServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RepairOrderDAO repairOrderDAO = new RepairOrderDAO();
        ServiceDAO serviceDAO = new ServiceDAO();
        PartDAO partDAO = new PartDAO();
        ApprovalDAO approvalDAO = new ApprovalDAO();
        InspectionDAO inspectionDAO = new InspectionDAO();
        User user = (User) request.getSession().getAttribute("currentUser");
        String path = request.getServletPath();
        try {
            if ("/mechanic/order-detail".equals(path)) {
                int orderId = Integer.parseInt(request.getParameter("id"));
                RepairOrder order = repairOrderDAO.getByIdWithDetails(orderId);
                if (order == null || !canAccess(user, order)) {
                    if (order != null) {
                        request.getSession().setAttribute("flashError",
                                "Bạn không được phân công phiếu " + order.getOrderCode() + " nên không thể xem hoặc xử lý.");
                    }
                    response.sendRedirect(request.getContextPath() + "/mechanic/orders");
                    return;
                }
                request.setAttribute("order", order);
                request.setAttribute("allServices", serviceDAO.getAllActive());
                request.setAttribute("allParts", partDAO.getAll());
                request.setAttribute("approvals", approvalDAO.getByOrderId(orderId));
                request.setAttribute("inspection", inspectionDAO.getByOrderId(orderId));
                request.getRequestDispatcher("/WEB-INF/views/mechanic/order-detail.jsp").forward(request, response);
            } else {
                request.setAttribute("orders", repairOrderDAO.getByMechanicId(user.getId()));
                request.getRequestDispatcher("/WEB-INF/views/mechanic/assigned-orders.jsp").forward(request, response);
            }
        } catch (RuntimeException e) {
            request.setAttribute("error", "Lỗi tải phiếu sửa chữa: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/mechanic/assigned-orders.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RepairOrderDAO repairOrderDAO = new RepairOrderDAO();
        ApprovalDAO approvalDAO = new ApprovalDAO();
        InspectionDAO inspectionDAO = new InspectionDAO();
        User user = (User) request.getSession().getAttribute("currentUser");
        int orderId = Integer.parseInt(request.getParameter("orderId"));
        String action = request.getParameter("action");

        try {
            // Chan ky thuat vien sua phieu khong duoc phan cong (chong IDOR khi gui form gia mao)
            RepairOrder target = repairOrderDAO.getByIdWithDetails(orderId);
            if (target == null || !canAccess(user, target)) {
                request.getSession().setAttribute("flashError", "Bạn không có quyền cập nhật phiếu sửa chữa này.");
                response.sendRedirect(request.getContextPath() + "/mechanic/orders");
                return;
            }
            String error = null;
            if ("updateProgress".equals(action)) {
                String diagnosis = request.getParameter("diagnosis");
                String status = request.getParameter("status");
                error = repairOrderDAO.updateProgress(orderId, null, diagnosis, status);
                if (error == null) {
                    request.getSession().setAttribute("flashSuccess", "Đã cập nhật chẩn đoán & trạng thái sửa chữa.");
                }
            } else if ("addService".equals(action)) {
                int serviceId = Integer.parseInt(request.getParameter("serviceId"));
                int qty = Integer.parseInt(request.getParameter("quantity"));
                error = repairOrderDAO.addService(orderId, serviceId, qty);
                if (error == null) {
                    request.getSession().setAttribute("flashSuccess", "Đã thêm dịch vụ vào phiếu sửa chữa.");
                }
            } else if ("removeService".equals(action)) {
                int itemId = Integer.parseInt(request.getParameter("itemId"));
                error = repairOrderDAO.removeService(itemId, orderId);
                if (error == null) {
                    request.getSession().setAttribute("flashSuccess", "Đã xóa dịch vụ khỏi phiếu.");
                }
            } else if ("addPart".equals(action)) {
                int partId = Integer.parseInt(request.getParameter("partId"));
                int qty = Integer.parseInt(request.getParameter("quantity"));
                error = repairOrderDAO.addPart(orderId, partId, qty);
                if (error == null) {
                    request.getSession().setAttribute("flashSuccess", "Đã xuất phụ tùng và tự động trừ tồn kho.");
                }
            } else if ("proposeExtra".equals(action)) {
                // Duyet bao gia phat sinh: KTV gui de xuat, khach dong y/tu choi tren tai khoan
                java.math.BigDecimal cost = new java.math.BigDecimal(request.getParameter("estimatedCost").trim());
                error = approvalDAO.create(orderId, request.getParameter("title"), request.getParameter("reason"), cost, user.getId());
                if (error == null) {
                    request.getSession().setAttribute("flashSuccess", "Đã gửi đề xuất phát sinh tới khách hàng, chờ khách duyệt.");
                }
            } else if ("saveInspection".equals(action)) {
                java.util.List<model.InspectionItem> items = new java.util.ArrayList<>();
                for (int i = 0; i < model.InspectionItem.DEFAULT_ITEMS.length; i++) {
                    String st = request.getParameter("inspect_status_" + i);
                    if (st == null || !java.util.Set.of("GOOD", "WARNING", "CRITICAL").contains(st)) {
                        continue; // hang muc chua danh gia
                    }
                    items.add(new model.InspectionItem(model.InspectionItem.DEFAULT_ITEMS[i], st,
                            request.getParameter("inspect_note_" + i)));
                }
                if (items.isEmpty()) {
                    error = "Hãy đánh giá ít nhất 1 hạng mục.";
                } else {
                    inspectionDAO.saveAll(orderId, items);
                    request.getSession().setAttribute("flashSuccess", "Đã lưu phiếu sức khỏe xe (" + items.size() + " hạng mục).");
                }
            } else if ("removePart".equals(action)) {
                int itemId = Integer.parseInt(request.getParameter("itemId"));
                error = repairOrderDAO.removePart(itemId, orderId);
                if (error == null) {
                    request.getSession().setAttribute("flashSuccess", "Đã gỡ phụ tùng và hoàn lại kho.");
                }
            }

            if (error != null) {
                request.getSession().setAttribute("flashError", error);
            }
        } catch (Exception e) {
            request.getSession().setAttribute("flashError", "Lỗi xử lý: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/mechanic/order-detail?id=" + orderId);
    }

    /** Ky thuat vien chi thao tac tren phieu duoc giao cho minh; ADMIN duoc xem tat ca. */
    private boolean canAccess(User user, RepairOrder order) {
        if (user == null) {
            return false;
        }
        if ("ADMIN".equals(user.getRole())) {
            return true;
        }
        return order.getMechanicId() != null && order.getMechanicId() == user.getId();
    }
}
