package controller;

import dal.SucKhoeXeDAO;
import dal.PhatSinhDAO;
import dal.PhuTungDAO;
import dal.PhieuSuaDAO;
import dal.DichVuDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.PhieuSua;
import model.TaiKhoan;

import java.io.IOException;

// phiếu sửa của kỹ thuật viên
@WebServlet(urlPatterns = {"/mechanic/orders", "/mechanic/order-detail"})
public class KyThuatVienServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // danh sách và chi tiết phiếu được giao
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PhieuSuaDAO phieuSuaDAO = new PhieuSuaDAO();
        DichVuDAO dichVuDAO = new DichVuDAO();
        PhuTungDAO phuTungDAO = new PhuTungDAO();
        PhatSinhDAO phatSinhDAO = new PhatSinhDAO();
        SucKhoeXeDAO sucKhoeXeDAO = new SucKhoeXeDAO();
        TaiKhoan nguoiDung = (TaiKhoan) request.getSession().getAttribute("nguoiDung");
        String duongDan = request.getServletPath();
        try {
            if ("/mechanic/order-detail".equals(duongDan)) {
                int phieuId = Integer.parseInt(request.getParameter("id"));
                PhieuSua phieu = phieuSuaDAO.layChiTiet(phieuId);
                if (phieu == null || !coQuyen(nguoiDung, phieu)) {
                    if (phieu != null) {
                        request.getSession().setAttribute("thongBaoLoi",
                                "Bạn không được phân công phiếu " + phieu.getMaPhieu() + " nên không thể xem hoặc xử lý.");
                    }
                    response.sendRedirect(request.getContextPath() + "/mechanic/orders");
                    return;
                }
                request.setAttribute("phieu", phieu);
                request.setAttribute("tatCaDichVu", dichVuDAO.layDangHoatDong());
                request.setAttribute("tatCaPhuTung", phuTungDAO.layTatCa());
                request.setAttribute("dsPhatSinh", phatSinhDAO.layTheoPhieu(phieuId));
                request.setAttribute("sucKhoeXe", sucKhoeXeDAO.layTheoPhieu(phieuId));
                request.getRequestDispatcher("/WEB-INF/views/mechanic/chitietphieu.jsp").forward(request, response);
            } else {
                request.setAttribute("dsPhieu", phieuSuaDAO.layTheoKyThuatVien(nguoiDung.getId()));
                request.getRequestDispatcher("/WEB-INF/views/mechanic/phieuduocgiao.jsp").forward(request, response);
            }
        } catch (RuntimeException e) {
            request.setAttribute("loi", "Lỗi tải phiếu sửa chữa: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/mechanic/phieuduocgiao.jsp").forward(request, response);
        }
    }

    // cập nhật tiến độ, dịch vụ, phụ tùng, sức khỏe xe
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PhieuSuaDAO phieuSuaDAO = new PhieuSuaDAO();
        PhatSinhDAO phatSinhDAO = new PhatSinhDAO();
        SucKhoeXeDAO sucKhoeXeDAO = new SucKhoeXeDAO();
        TaiKhoan nguoiDung = (TaiKhoan) request.getSession().getAttribute("nguoiDung");
        int phieuId = Integer.parseInt(request.getParameter("orderId"));
        String hanhDong = request.getParameter("action");

        try {
            // kỹ thuật viên chỉ được sửa phiếu được giao
            PhieuSua trangDich = phieuSuaDAO.layChiTiet(phieuId);
            if (trangDich == null || !coQuyen(nguoiDung, trangDich)) {
                request.getSession().setAttribute("thongBaoLoi", "Bạn không có quyền cập nhật phiếu sửa chữa này.");
                response.sendRedirect(request.getContextPath() + "/mechanic/orders");
                return;
            }
            String loi = null;
            if ("updateProgress".equals(hanhDong)) {
                String chanDoan = request.getParameter("diagnosis");
                String trangThai = request.getParameter("status");
                loi = phieuSuaDAO.capNhatTienDo(phieuId, null, chanDoan, trangThai);
                if (loi == null) {
                    request.getSession().setAttribute("thongBao", "Đã cập nhật chẩn đoán & trạng thái sửa chữa.");
                }
            } else if ("addService".equals(hanhDong)) {
                int dichVuId = Integer.parseInt(request.getParameter("serviceId"));
                int soLuong = Integer.parseInt(request.getParameter("quantity"));
                loi = phieuSuaDAO.themDichVu(phieuId, dichVuId, soLuong);
                if (loi == null) {
                    request.getSession().setAttribute("thongBao", "Đã thêm dịch vụ vào phiếu sửa chữa.");
                }
            } else if ("removeService".equals(hanhDong)) {
                int mucId = Integer.parseInt(request.getParameter("itemId"));
                loi = phieuSuaDAO.xoaDichVu(mucId, phieuId);
                if (loi == null) {
                    request.getSession().setAttribute("thongBao", "Đã xóa dịch vụ khỏi phiếu.");
                }
            } else if ("addPart".equals(hanhDong)) {
                int phuTungId = Integer.parseInt(request.getParameter("partId"));
                int soLuong = Integer.parseInt(request.getParameter("quantity"));
                loi = phieuSuaDAO.themPhuTung(phieuId, phuTungId, soLuong);
                if (loi == null) {
                    request.getSession().setAttribute("thongBao", "Đã xuất phụ tùng và tự động trừ tồn kho.");
                }
            } else if ("proposeExtra".equals(hanhDong)) {
                // đề xuất phát sinh
                java.math.BigDecimal chiPhi = new java.math.BigDecimal(request.getParameter("estimatedCost").trim());
                loi = phatSinhDAO.themMoi(phieuId, request.getParameter("title"), request.getParameter("reason"), chiPhi, nguoiDung.getId());
                if (loi == null) {
                    request.getSession().setAttribute("thongBao", "Đã gửi đề xuất phát sinh tới khách hàng, chờ khách duyệt.");
                }
            } else if ("saveInspection".equals(hanhDong)) {
                java.util.List<model.HangMucKiemTra> dsMuc = new java.util.ArrayList<>();
                for (int i = 0; i < model.HangMucKiemTra.HANG_MUC_MAC_DINH.length; i++) {
                    String st = request.getParameter("inspect_status_" + i);
                    if (st == null || !java.util.Set.of("GOOD", "WARNING", "CRITICAL").contains(st)) {
                        continue;
                    }
                    dsMuc.add(new model.HangMucKiemTra(model.HangMucKiemTra.HANG_MUC_MAC_DINH[i], st,
                            request.getParameter("inspect_note_" + i)));
                }
                if (dsMuc.isEmpty()) {
                    loi = "Hãy đánh giá ít nhất 1 hạng mục.";
                } else {
                    sucKhoeXeDAO.luuTatCa(phieuId, dsMuc);
                    request.getSession().setAttribute("thongBao", "Đã lưu phiếu sức khỏe xe (" + dsMuc.size() + " hạng mục).");
                }
            } else if ("removePart".equals(hanhDong)) {
                int mucId = Integer.parseInt(request.getParameter("itemId"));
                loi = phieuSuaDAO.xoaPhuTung(mucId, phieuId);
                if (loi == null) {
                    request.getSession().setAttribute("thongBao", "Đã gỡ phụ tùng và hoàn lại kho.");
                }
            }

            if (loi != null) {
                request.getSession().setAttribute("thongBaoLoi", loi);
            }
        } catch (Exception e) {
            request.getSession().setAttribute("thongBaoLoi", "Lỗi xử lý: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/mechanic/order-detail?id=" + phieuId);
    }

    // kiểm tra quyền xem phiếu
    private boolean coQuyen(TaiKhoan nguoiDung, PhieuSua phieu) {
        if (nguoiDung == null) {
            return false;
        }
        if ("ADMIN".equals(nguoiDung.getQuyen())) {
            return true;
        }
        return phieu.getKyThuatVienId() != null && phieu.getKyThuatVienId() == nguoiDung.getId();
    }
}
