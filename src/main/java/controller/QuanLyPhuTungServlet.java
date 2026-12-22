package controller;

import dal.PhuTungDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.PhuTung;

import java.io.IOException;
import java.math.BigDecimal;

// quản lý kho phụ tùng
@WebServlet("/admin/parts")
public class QuanLyPhuTungServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // hiển thị, tìm kiếm phụ tùng
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PhuTungDAO phuTungDAO = new PhuTungDAO();
        try {
            String q = PhanTrang.tuKhoa(request);
            boolean chiSapHet = "1".equals(request.getParameter("low"));
            int tong = phuTungDAO.demKetQua(q, chiSapHet);
            int trang = Math.min(PhanTrang.trangHienTai(request), PhanTrang.tongSoTrang(tong));
            request.setAttribute("q", q);
            request.setAttribute("chiSapHet", chiSapHet);
            request.setAttribute("dsPhuTung", phuTungDAO.timKiem(q, chiSapHet, PhanTrang.viTri(trang), PhanTrang.SO_DONG_MOI_TRANG));
            PhanTrang.ganVaoTrang(request, trang, tong, request.getContextPath() + "/admin/parts?q="
                    + PhanTrang.maHoa(q) + (chiSapHet ? "&low=1" : ""));
            String suaId = request.getParameter("editId");
            if (suaId != null && !suaId.isEmpty()) {
                request.setAttribute("phuTungSua", phuTungDAO.layTheoId(Integer.parseInt(suaId)));
            }
        } catch (RuntimeException e) {
            request.setAttribute("loi", "Lỗi tải danh sách phụ tùng: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/phutung.jsp").forward(request, response);
    }

    // thêm, sửa, xóa, nhập kho
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PhuTungDAO phuTungDAO = new PhuTungDAO();
        String hanhDong = request.getParameter("action");
        try {
            if ("delete".equals(hanhDong)) {
                int id = Integer.parseInt(request.getParameter("id"));
                phuTungDAO.xoa(id);
                request.getSession().setAttribute("thongBao", "Đã xóa phụ tùng.");
            } else if ("importStock".equals(hanhDong)) {
                int phuTungId = Integer.parseInt(request.getParameter("partId"));
                int soLuong = Integer.parseInt(request.getParameter("importQty"));
                String loi = phuTungDAO.nhapKho(phuTungId, soLuong);
                if (loi != null) {
                    request.getSession().setAttribute("thongBaoLoi", loi);
                } else {
                    request.getSession().setAttribute("thongBao", "Nhập thêm +" + soLuong + " vào kho thành công!");
                }
            } else {
                PhuTung p = new PhuTung();
                String idChuoi = request.getParameter("id");
                if (idChuoi != null && !idChuoi.isEmpty()) {
                    p.setId(Integer.parseInt(idChuoi));
                }
                p.setMaPhuTung(request.getParameter("partCode"));
                p.setTen(request.getParameter("name"));
                p.setHangXe(request.getParameter("brand"));
                p.setDonViTinh(request.getParameter("unit"));
                p.setDonGia(new BigDecimal(request.getParameter("unitPrice")));
                p.setSoLuongTon(Integer.parseInt(request.getParameter("stockQuantity")));
                p.setTonToiThieu(Integer.parseInt(request.getParameter("minStock")));
                p.setMoTa(request.getParameter("description"));

                String loi = phuTungDAO.luuPhuTung(p);
                if (loi != null) {
                    request.getSession().setAttribute("thongBaoLoi", loi);
                } else {
                    request.getSession().setAttribute("thongBao", "Lưu phụ tùng thành công!");
                }
            }
        } catch (Exception e) {
            request.getSession().setAttribute("thongBaoLoi", "Lỗi thao tác phụ tùng: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/admin/parts");
    }
}
