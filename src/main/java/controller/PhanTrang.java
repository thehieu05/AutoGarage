package controller;

import jakarta.servlet.http.HttpServletRequest;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

// hỗ trợ phân trang, tìm kiếm
public final class PhanTrang {

    public static final int SO_DONG_MOI_TRANG = 10;

    private PhanTrang() {
    }

    // lấy từ khóa tìm kiếm
    public static String tuKhoa(HttpServletRequest request) {
        String q = request.getParameter("q");
        q = q == null ? "" : q.trim();
        request.setAttribute("tuKhoaUrl", maHoa(q));
        return q;
    }

    // lấy số trang hiện tại
    public static int trangHienTai(HttpServletRequest request) {
        try {
            int p = Integer.parseInt(request.getParameter("page"));
            return Math.max(p, 1);
        } catch (Exception e) {
            return 1;
        }
    }

    // tính tổng số trang
    public static int tongSoTrang(int tongSoDong) {
        return Math.max(1, (int) Math.ceil(tongSoDong / (double) SO_DONG_MOI_TRANG));
    }

    // vị trí bắt đầu lấy dữ liệu
    public static int viTri(int trang) {
        return (trang - 1) * SO_DONG_MOI_TRANG;
    }

    // mã hóa chuỗi đưa lên URL
    public static String maHoa(String giaTri) {
        return URLEncoder.encode(giaTri == null ? "" : giaTri, StandardCharsets.UTF_8);
    }

    // gửi thông tin phân trang sang JSP
    public static void ganVaoTrang(HttpServletRequest request, int trang, int tongSoDong, String linkCoBan) {
        request.setAttribute("trangHienTai", trang);
        request.setAttribute("tongSoTrang", tongSoTrang(tongSoDong));
        request.setAttribute("tongSoDong", tongSoDong);
        request.setAttribute("soDongMoiTrang", SO_DONG_MOI_TRANG);
        request.setAttribute("linkTrang", linkCoBan);
    }
}
