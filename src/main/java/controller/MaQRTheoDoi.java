package controller;

import jakarta.servlet.http.HttpServletRequest;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

// tạo link và QR theo dõi phiếu
public final class MaQRTheoDoi {

    private static final String KHOA_BI_MAT = "AutoGarage-PRO-2026-tracking";

    private MaQRTheoDoi() {
    }

    // tạo mã bảo vệ cho link theo dõi
    public static String maBaoVe(String maPhieu) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest((maPhieu + "|" + KHOA_BI_MAT).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 6; i++) {
                sb.append(String.format("%02x", h[i]));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    // kiểm tra mã trên link
    public static boolean hopLe(String maPhieu, String maBaoVe) {
        return maPhieu != null && maBaoVe != null && MessageDigest.isEqual(
                maBaoVe(maPhieu).getBytes(StandardCharsets.UTF_8), maBaoVe.getBytes(StandardCharsets.UTF_8));
    }

    // tạo link theo dõi
    public static String linkTheoDoi(HttpServletRequest request, String maPhieu) {
        String base = request.getScheme() + "://" + request.getServerName()
                + (request.getServerPort() == 80 || request.getServerPort() == 443 ? "" : ":" + request.getServerPort())
                + request.getContextPath();
        return base + "/track?code=" + PhanTrang.maHoa(maPhieu) + "&t=" + maBaoVe(maPhieu);
    }

    // tạo ảnh QR từ link
    public static String linkAnhQr(HttpServletRequest request, String maPhieu) {
        return "https://api.qrserver.com/v1/create-qr-code/?size=220x220&margin=8&data="
                + PhanTrang.maHoa(linkTheoDoi(request, maPhieu));
    }

    // gửi link và QR sang JSP
    public static void ganVaoTrang(HttpServletRequest request, String maPhieu) {
        request.setAttribute("linkTheoDoi", linkTheoDoi(request, maPhieu));
        request.setAttribute("linkQrTheoDoi", linkAnhQr(request, maPhieu));
    }
}
