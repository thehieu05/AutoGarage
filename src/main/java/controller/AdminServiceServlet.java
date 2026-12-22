package controller;

import dal.ServiceDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Service;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/admin/services")
public class AdminServiceServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ServiceDAO serviceDAO = new ServiceDAO();
        try {
            request.setAttribute("services", serviceDAO.getAll());
            String editId = request.getParameter("editId");
            if (editId != null && !editId.isEmpty()) {
                request.setAttribute("editService", serviceDAO.getById(Integer.parseInt(editId)));
            }
        } catch (RuntimeException e) {
            request.setAttribute("error", "Lỗi tải danh mục dịch vụ: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/services.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ServiceDAO serviceDAO = new ServiceDAO();
        String action = request.getParameter("action");
        try {
            if ("delete".equals(action)) {
                int id = Integer.parseInt(request.getParameter("id"));
                serviceDAO.delete(id);
                request.getSession().setAttribute("flashSuccess", "Đã xóa dịch vụ.");
            } else {
                Service s = new Service();
                String idStr = request.getParameter("id");
                if (idStr != null && !idStr.isEmpty()) {
                    s.setId(Integer.parseInt(idStr));
                }
                s.setServiceCode(request.getParameter("serviceCode"));
                s.setName(request.getParameter("name"));
                s.setCategory(request.getParameter("category"));
                s.setDescription(request.getParameter("description"));
                s.setPrice(new BigDecimal(request.getParameter("price")));
                s.setEstimatedMinutes(Integer.parseInt(request.getParameter("estimatedMinutes")));
                s.setActive("1".equals(request.getParameter("isActive")) || "on".equals(request.getParameter("isActive")));

                String error = serviceDAO.saveService(s);
                if (error != null) {
                    request.getSession().setAttribute("flashError", error);
                } else {
                    request.getSession().setAttribute("flashSuccess", "Lưu thông tin dịch vụ thành công!");
                }
            }
        } catch (Exception e) {
            request.getSession().setAttribute("flashError", "Không thể thực hiện (có thể mã bị trùng hoặc đang được sử dụng): " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/admin/services");
    }
}
