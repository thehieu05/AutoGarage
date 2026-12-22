package controller;

import dal.HoaDonDAO;
import dal.PhieuSuaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.HoaDon;
import model.PhieuSua;
import model.TaiKhoan;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

// quản lý hóa đơn
@WebServlet(urlPatterns = {"/admin/invoices", "/admin/invoice-print", "/admin/invoice-export"})
public class QuanLyHoaDonServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // danh sách, in, xuất hóa đơn
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HoaDonDAO hoaDonDAO = new HoaDonDAO();
        PhieuSuaDAO phieuSuaDAO = new PhieuSuaDAO();
        String duongDan = request.getServletPath();
        try {
            if ("/admin/invoice-print".equals(duongDan)) {
                int id = Integer.parseInt(request.getParameter("id"));
                HoaDon hoaDon = hoaDonDAO.layTheoId(id);
                if (hoaDon == null) {
                    response.sendRedirect(request.getContextPath() + "/admin/invoices");
                    return;
                }
                PhieuSua phieu = phieuSuaDAO.layChiTiet(hoaDon.getPhieuSuaId());
                request.setAttribute("hoaDon", hoaDon);
                request.setAttribute("phieu", phieu);
                request.setAttribute("linkQr", MaQRThanhToan.linkAnh(hoaDon.getTongTien(), hoaDon.getMaHoaDon()));
                MaQRTheoDoi.ganVaoTrang(request, phieu.getMaPhieu());
                request.setAttribute("nganHang", MaQRThanhToan.NGAN_HANG);
                request.setAttribute("soTaiKhoan", MaQRThanhToan.SO_TAI_KHOAN);
                request.setAttribute("tenTaiKhoan", MaQRThanhToan.TEN_TAI_KHOAN);
                request.getRequestDispatcher("/WEB-INF/views/admin/inhoadon.jsp").forward(request, response);
            } else if ("/admin/invoice-export".equals(duongDan)) {
                xuatCsv(request, response);
            } else {
                String q = PhanTrang.tuKhoa(request);
                int tong = hoaDonDAO.demKetQua(q);
                int trang = Math.min(PhanTrang.trangHienTai(request), PhanTrang.tongSoTrang(tong));
                request.setAttribute("q", q);
                request.setAttribute("dsHoaDon", hoaDonDAO.timKiem(q, PhanTrang.viTri(trang), PhanTrang.SO_DONG_MOI_TRANG));
                request.setAttribute("soHoaDon", hoaDonDAO.demTatCa());
                PhanTrang.ganVaoTrang(request, trang, tong,
                        request.getContextPath() + "/admin/invoices?q=" + PhanTrang.maHoa(q));
                request.setAttribute("soLieu", hoaDonDAO.laySoLieu());
                request.getRequestDispatcher("/WEB-INF/views/admin/hoadon.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            request.setAttribute("loi", "Lỗi tải hóa đơn: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/admin/hoadon.jsp").forward(request, response);
        }
    }

    // thanh toán và tạo hóa đơn
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HoaDonDAO hoaDonDAO = new HoaDonDAO();
        TaiKhoan quanTri = (TaiKhoan) request.getSession().getAttribute("nguoiDung");
        try {
            int phieuId = Integer.parseInt(request.getParameter("orderId"));
            String phuongThuc = request.getParameter("paymentMethod");
            String giamGiaStr = request.getParameter("discount");
            BigDecimal giamGia = (giamGiaStr != null && !giamGiaStr.trim().isEmpty())
                    ? new BigDecimal(giamGiaStr.trim()) : BigDecimal.ZERO;

            int hoaDonId = hoaDonDAO.thanhToan(phieuId, phuongThuc, giamGia, quanTri.getId());
            request.getSession().setAttribute("thongBao", "Thanh toán và xuất hóa đơn thành công!");
            response.sendRedirect(request.getContextPath() + "/admin/invoice-print?id=" + hoaDonId);
        } catch (Exception e) {
            request.getSession().setAttribute("thongBaoLoi", "Lỗi lập hóa đơn: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/admin/orders");
        }
    }

    // xuất hóa đơn ra CSV mở bằng Excel
    private void xuatCsv(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        HoaDonDAO hoaDonDAO = new HoaDonDAO();
        String q = PhanTrang.tuKhoa(request);
        List<HoaDon> dsHoaDon = hoaDonDAO.timKiem(q, 0, 0);
        SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        String tenFile = "HoaDon_AutoGarage_" + new SimpleDateFormat("yyyyMMdd_HHmm").format(new java.util.Date()) + ".csv";

        response.setContentType("text/csv; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + tenFile + "\"");

        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("STT,Mã hóa đơn,Mã phiếu,Khách hàng,Số điện thoại,Biển số,Xe,Phương thức,Giảm giá (đ),Thực thu (đ),Thời gian,Thu ngân\r\n");
        BigDecimal tong = BigDecimal.ZERO;
        int stt = 1;
        for (HoaDon inv : dsHoaDon) {
            sb.append(stt++).append(',')
              .append(chuanHoaCsv(inv.getMaHoaDon())).append(',')
              .append(chuanHoaCsv(inv.getMaPhieu())).append(',')
              .append(chuanHoaCsv(inv.getTenKhachHang())).append(',')
              .append(inv.getSdtKhachHang() == null ? "" : "\"=\"\"" + inv.getSdtKhachHang() + "\"\"\"").append(',') // giữ số 0 đầu
              .append(chuanHoaCsv(inv.getBienSo())).append(',')
              .append(chuanHoaCsv(inv.getThongTinXe())).append(',')
              .append(chuanHoaCsv(inv.getPhuongThuc())).append(',')
              .append(inv.getGiamGia() == null ? "0" : inv.getGiamGia().toPlainString()).append(',')
              .append(inv.getTongTien() == null ? "0" : inv.getTongTien().toPlainString()).append(',')
              .append(chuanHoaCsv(inv.getNgayThanhToan() == null ? "" : df.format(inv.getNgayThanhToan()))).append(',')
              .append(chuanHoaCsv(inv.getTenNguoiTao()))
              .append("\r\n");
            if (inv.getTongTien() != null) {
                tong = tong.add(inv.getTongTien());
            }
        }
        sb.append(",,,,,,,,TỔNG CỘNG,").append(tong.toPlainString()).append(",,\r\n");

        try (PrintWriter out = response.getWriter()) {
            out.write(sb.toString());
        }
    }

    // xử lý dấu phẩy, dấu nháy trong CSV
    private static String chuanHoaCsv(String giaTri) {
        if (giaTri == null) {
            return "";
        }
        return "\"" + giaTri.replace("\"", "\"\"") + "\"";
    }
}
