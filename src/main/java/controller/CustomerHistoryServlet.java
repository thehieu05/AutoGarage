package controller;

import dal.ReviewDAO;
import dal.InspectionDAO;
import dal.ApprovalDAO;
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

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RepairOrderDAO repairOrderDAO = new RepairOrderDAO();
        InvoiceDAO invoiceDAO = new InvoiceDAO();
        ApprovalDAO approvalDAO = new ApprovalDAO();
        InspectionDAO inspectionDAO = new InspectionDAO();
        ReviewDAO reviewDAO = new ReviewDAO();
        User user = (User) request.getSession().getAttribute("currentUser");
        String orderIdStr = request.getParameter("orderId");

        try {
            if (orderIdStr != null && !orderIdStr.isEmpty()) {
                int orderId = Integer.parseInt(orderIdStr);
                RepairOrder detail = repairOrderDAO.getByIdWithDetails(orderId);
                if (detail != null && detail.getCustomerId() == user.getId()) {
                    request.setAttribute("selectedOrder", detail);
                    Invoice inv = invoiceDAO.getByRepairOrderId(orderId);
                    request.setAttribute("selectedInvoice", inv);
                    request.setAttribute("approvals", approvalDAO.getByOrderId(orderId));
                    if (inspectionDAO.hasInspection(orderId)) {
                        request.setAttribute("inspection", inspectionDAO.getByOrderId(orderId));
                    }
                    request.setAttribute("review", reviewDAO.getByOrderId(orderId));
                    TrackingHelper.apply(request, detail.getOrderCode());
                    // Phieu sua xong chua thanh toan -> hien ma VietQR de khach chuyen khoan
                    if ("COMPLETED".equals(detail.getStatus())) {
                        request.setAttribute("qrUrl", PaymentQr.imageUrl(detail.getTotalAmount(), detail.getOrderCode()));
                        request.setAttribute("bankId", PaymentQr.BANK_ID);
                        request.setAttribute("bankAccountNo", PaymentQr.ACCOUNT_NO);
                        request.setAttribute("bankAccountName", PaymentQr.ACCOUNT_NAME);
                    }
                }
            }
            request.setAttribute("orders", repairOrderDAO.getByCustomerId(user.getId()));
            request.setAttribute("pendingApprovals", approvalDAO.countPendingByCustomer(user.getId()));
        } catch (RuntimeException e) {
            request.setAttribute("error", "Lỗi tải lịch sử sửa chữa: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/customer/history.jsp").forward(request, response);
    }

    /** Khach hang: dong y / tu choi de xuat phat sinh, gui danh gia sao. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ApprovalDAO approvalDAO = new ApprovalDAO();
        ReviewDAO reviewDAO = new ReviewDAO();
        User user = (User) request.getSession().getAttribute("currentUser");
        String action = request.getParameter("action");
        String orderId = request.getParameter("orderId");
        try {
            String error;
            String success;
            if ("approve".equals(action) || "reject".equals(action)) {
                int approvalId = Integer.parseInt(request.getParameter("approvalId"));
                boolean ok = "approve".equals(action);
                error = approvalDAO.respond(approvalId, user.getId(), ok, request.getParameter("note"));
                success = ok ? "Đã đồng ý hạng mục phát sinh. Kỹ thuật viên sẽ tiến hành sửa."
                             : "Đã từ chối hạng mục phát sinh. Gara sẽ không thực hiện hạng mục này.";
            } else if ("review".equals(action)) {
                int rating = Integer.parseInt(request.getParameter("rating"));
                error = reviewDAO.create(Integer.parseInt(orderId), user.getId(), rating, request.getParameter("comment"));
                success = "Cảm ơn bạn đã đánh giá dịch vụ! ⭐";
            } else {
                error = "Thao tác không hợp lệ.";
                success = null;
            }
            request.getSession().setAttribute(error == null ? "flashSuccess" : "flashError", error == null ? success : error);
        } catch (NumberFormatException e) {
            request.getSession().setAttribute("flashError", "Dữ liệu gửi lên không hợp lệ.");
        } catch (SQLException e) {
            request.getSession().setAttribute("flashError", "Lỗi xử lý: " + e.getMessage());
        }
        String back = request.getContextPath() + "/customer/history"
                + (orderId != null && orderId.matches("\\d+") ? "?orderId=" + orderId : "");
        response.sendRedirect(back);
    }
}
