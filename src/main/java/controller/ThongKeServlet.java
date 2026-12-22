package controller;

import dal.DanhGiaDAO;
import dal.LichHenDAO;
import dal.HoaDonDAO;
import dal.PhuTungDAO;
import dal.PhieuSuaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Map;

// trang thống kê của admin
@WebServlet("/admin/dashboard")
public class ThongKeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // lấy số liệu thống kê
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HoaDonDAO hoaDonDAO = new HoaDonDAO();
        LichHenDAO lichHenDAO = new LichHenDAO();
        PhieuSuaDAO phieuSuaDAO = new PhieuSuaDAO();
        PhuTungDAO phuTungDAO = new PhuTungDAO();
        DanhGiaDAO danhGiaDAO = new DanhGiaDAO();
        try {
            request.setAttribute("soLieu", hoaDonDAO.laySoLieu());
            request.setAttribute("soLichChoDuyet", lichHenDAO.layTatCa("PENDING"));
            request.setAttribute("phieuGanDay", phieuSuaDAO.layTatCa("ALL"));
            request.setAttribute("dsSapHet", phuTungDAO.laySapHet());
            // đánh giá KTV
            try {
                request.setAttribute("dsDiem", danhGiaDAO.layDiemKyThuatVien());
                request.setAttribute("danhGiaMoi", danhGiaDAO.layMoiNhat(4));
                double[] diemChung = danhGiaDAO.layDiemChung();
                request.setAttribute("diemTrungBinh", diemChung[0]);
                request.setAttribute("soLuotDanhGia", (int) diemChung[1]);
            } catch (RuntimeException e) {
                request.setAttribute("diemTrungBinh", 0);
                request.setAttribute("soLuotDanhGia", 0);
            }

            // dữ liệu biểu đồ
            Map<String, BigDecimal> doanhThu = hoaDonDAO.layDoanhThuCacThang(6);
            Map<String, Integer> theoNhom = phieuSuaDAO.demTheoNhomDichVu();
            request.setAttribute("tenThang", doiChuSangJson(doanhThu.keySet()));
            request.setAttribute("doanhThuTheoThang", doiSoSangJson(doanhThu.values()));
            request.setAttribute("tenNhom", doiChuSangJson(theoNhom.keySet()));
            request.setAttribute("soLuotTheoNhom", doiSoSangJson(theoNhom.values()));
        } catch (SQLException e) {
            request.setAttribute("loi", "Lỗi tải dữ liệu tổng quan: " + e.getMessage());
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/thongke.jsp").forward(request, response);
    }

    // đổi danh sách chữ sang JSON cho biểu đồ
    private static String doiChuSangJson(Collection<String> dsMuc) {
        StringBuilder sb = new StringBuilder("[");
        for (String muc : dsMuc) {
            if (sb.length() > 1) {
                sb.append(',');
            }
            sb.append('"').append(muc.replace("\\", "\\\\").replace("\"", "\\\"")
                    .replace("<", "\\u003c")).append('"');
        }
        return sb.append(']').toString();
    }

    // đổi danh sách số sang JSON cho biểu đồ
    private static String doiSoSangJson(Collection<? extends Number> dsMuc) {
        StringBuilder sb = new StringBuilder("[");
        for (Number n : dsMuc) {
            if (sb.length() > 1) {
                sb.append(',');
            }
            sb.append(n instanceof BigDecimal ? ((BigDecimal) n).toPlainString() : String.valueOf(n));
        }
        return sb.append(']').toString();
    }
}
