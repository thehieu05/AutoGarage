package controller;

import dal.PartDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Part;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/admin/parts")
public class AdminPartServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PartDAO partDAO = new PartDAO();
        try {
            String q = PageHelper.keyword(request);
            boolean lowOnly = "1".equals(request.getParameter("low"));
            int total = partDAO.countSearch(q, lowOnly);
            int page = Math.min(PageHelper.requestedPage(request), PageHelper.totalPages(total));
            request.setAttribute("q", q);
            request.setAttribute("lowOnly", lowOnly);
            request.setAttribute("parts", partDAO.search(q, lowOnly, PageHelper.offset(page), PageHelper.PAGE_SIZE));
            PageHelper.apply(request, page, total, request.getContextPath() + "/admin/parts?q="
                    + PageHelper.encode(q) + (lowOnly ? "&low=1" : ""));
            String editId = request.getParameter("editId");
            if (editId != null && !editId.isEmpty()) {
                request.setAttribute("editPart", partDAO.getById(Integer.parseInt(editId)));
            }
        } catch (RuntimeException e) {
            request.setAttribute("error", "Lỗi tải danh sách phụ tùng: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/parts.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PartDAO partDAO = new PartDAO();
        String action = request.getParameter("action");
        try {
            if ("delete".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                partDAO.delete(id);
                request.getSession().setAttribute("flashSuccess", "Đã xóa phụ tùng.");
            } else if ("importStock".equals(action)) {
                int partId = Integer.parseInt(request.getParameter("partId"));
                int qty = Integer.parseInt(request.getParameter("importQty"));
                String error = partDAO.importStock(partId, qty);
                if (error != null) {
                    request.getSession().setAttribute("flashError", error);
                } else {
                    request.getSession().setAttribute("flashSuccess", "Nhập thêm +" + qty + " vào kho thành công!");
                }
            } else {
                Part p = new Part();
                String idStr = request.getParameter("id");
                if (idStr != null && !idStr.isEmpty()) {
                    p.setId(Integer.parseInt(idStr));
                }
                p.setPartCode(request.getParameter("partCode"));
                p.setName(request.getParameter("name"));
                p.setBrand(request.getParameter("brand"));
                p.setUnit(request.getParameter("unit"));
                p.setUnitPrice(new BigDecimal(request.getParameter("unitPrice")));
                p.setStockQuantity(Integer.parseInt(request.getParameter("stockQuantity")));
                p.setMinStock(Integer.parseInt(request.getParameter("minStock")));
                p.setDescription(request.getParameter("description"));

                String error = partDAO.savePart(p);
                if (error != null) {
                    request.getSession().setAttribute("flashError", error);
                } else {
                    request.getSession().setAttribute("flashSuccess", "Lưu phụ tùng thành công!");
                }
            }
        } catch (Exception e) {
            request.getSession().setAttribute("flashError", "Lỗi thao tác phụ tùng: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/admin/parts");
    }
}
