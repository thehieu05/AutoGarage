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
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

@WebServlet(urlPatterns = {"/admin/invoices", "/admin/invoice-print", "/admin/invoice-export"})
public class AdminInvoiceServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        InvoiceDAO invoiceDAO = new InvoiceDAO();
        RepairOrderDAO repairOrderDAO = new RepairOrderDAO();
        String path = request.getServletPath();
        try {
            if ("/admin/invoice-print".equals(path)) {
                int id = Integer.parseInt(request.getParameter("id"));
                Invoice invoice = invoiceDAO.getById(id);
                if (invoice == null) {
                    response.sendRedirect(request.getContextPath() + "/admin/invoices");
                    return;
                }
                RepairOrder order = repairOrderDAO.getByIdWithDetails(invoice.getRepairOrderId());
                request.setAttribute("invoice", invoice);
                request.setAttribute("order", order);
                request.setAttribute("qrUrl", PaymentQr.imageUrl(invoice.getTotalAmount(), invoice.getInvoiceCode()));
                TrackingHelper.apply(request, order.getOrderCode());
                request.setAttribute("bankId", PaymentQr.BANK_ID);
                request.setAttribute("bankAccountNo", PaymentQr.ACCOUNT_NO);
                request.setAttribute("bankAccountName", PaymentQr.ACCOUNT_NAME);
                request.getRequestDispatcher("/WEB-INF/views/admin/invoice-print.jsp").forward(request, response);
            } else if ("/admin/invoice-export".equals(path)) {
                exportCsv(request, response);
            } else {
                String q = PageHelper.keyword(request);
                int total = invoiceDAO.countSearch(q);
                int page = Math.min(PageHelper.requestedPage(request), PageHelper.totalPages(total));
                request.setAttribute("q", q);
                request.setAttribute("invoices", invoiceDAO.search(q, PageHelper.offset(page), PageHelper.PAGE_SIZE));
                request.setAttribute("invoiceCount", invoiceDAO.countAll());
                PageHelper.apply(request, page, total,
                        request.getContextPath() + "/admin/invoices?q=" + PageHelper.encode(q));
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
        InvoiceDAO invoiceDAO = new InvoiceDAO();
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

    /**
     * Xuat danh sach hoa don (theo tu khoa dang loc) ra file CSV UTF-8 co BOM:
     * mo truc tiep bang Microsoft Excel van hien dung tieng Viet.
     */
    private void exportCsv(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        InvoiceDAO invoiceDAO = new InvoiceDAO();
        String q = PageHelper.keyword(request);
        List<Invoice> invoices = invoiceDAO.search(q, 0, 0);
        SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        String fileName = "HoaDon_AutoGarage_" + new SimpleDateFormat("yyyyMMdd_HHmm").format(new java.util.Date()) + ".csv";

        response.setContentType("text/csv; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");

        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("STT,Mã hóa đơn,Mã phiếu,Khách hàng,Số điện thoại,Biển số,Xe,Phương thức,Giảm giá (đ),Thực thu (đ),Thời gian,Thu ngân\r\n");
        BigDecimal sum = BigDecimal.ZERO;
        int stt = 1;
        for (Invoice inv : invoices) {
            sb.append(stt++).append(',')
              .append(csv(inv.getInvoiceCode())).append(',')
              .append(csv(inv.getOrderCode())).append(',')
              .append(csv(inv.getCustomerName())).append(',')
              .append(inv.getCustomerPhone() == null ? "" : "\"=\"\"" + inv.getCustomerPhone() + "\"\"\"").append(',') // giu so 0 dau khi mo bang Excel
              .append(csv(inv.getLicensePlate())).append(',')
              .append(csv(inv.getVehicleInfo())).append(',')
              .append(csv(inv.getPaymentMethod())).append(',')
              .append(inv.getDiscount() == null ? "0" : inv.getDiscount().toPlainString()).append(',')
              .append(inv.getTotalAmount() == null ? "0" : inv.getTotalAmount().toPlainString()).append(',')
              .append(csv(inv.getPaidAt() == null ? "" : df.format(inv.getPaidAt()))).append(',')
              .append(csv(inv.getCreatedByName()))
              .append("\r\n");
            if (inv.getTotalAmount() != null) {
                sum = sum.add(inv.getTotalAmount());
            }
        }
        sb.append(",,,,,,,,TỔNG CỘNG,").append(sum.toPlainString()).append(",,\r\n");

        try (PrintWriter out = response.getWriter()) {
            out.write(sb.toString());
        }
    }

    private static String csv(String value) {
        if (value == null) {
            return "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
