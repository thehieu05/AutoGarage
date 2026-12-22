package controller;

import jakarta.servlet.http.HttpServletRequest;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Ma QR tra cuu nhanh tien do sua chua.
 * Link tra cuu co kem "token" ky tu ma phieu -> nguoi ngoai khong the doan ma phieu de xem xe nguoi khac.
 */
public final class TrackingHelper {

    /** Chuoi bi mat dung de ky token (doi chuoi nay khi trien khai that). */
    private static final String SECRET = "AutoGarage-PRO-2026-tracking";

    private TrackingHelper() {
    }

    public static String token(String orderCode) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest((orderCode + "|" + SECRET).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 6; i++) {
                sb.append(String.format("%02x", h[i]));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static boolean isValid(String orderCode, String token) {
        return orderCode != null && token != null && MessageDigest.isEqual(
                token(orderCode).getBytes(StandardCharsets.UTF_8), token.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Link tuyet doi toi trang tra cuu. Luu y: neu mo web bang "localhost" thi dien thoai khong mo duoc link;
     * khi demo hay mo web bang dia chi IP LAN cua may (VD http://192.168.1.5:8080/AutoGarage/).
     */
    public static String trackUrl(HttpServletRequest request, String orderCode) {
        String base = request.getScheme() + "://" + request.getServerName()
                + (request.getServerPort() == 80 || request.getServerPort() == 443 ? "" : ":" + request.getServerPort())
                + request.getContextPath();
        return base + "/track?code=" + PageHelper.encode(orderCode) + "&t=" + token(orderCode);
    }

    /** Anh ma QR (dich vu tao QR mien phi api.qrserver.com) tro toi link tra cuu. */
    public static String qrImageUrl(HttpServletRequest request, String orderCode) {
        return "https://api.qrserver.com/v1/create-qr-code/?size=220x220&margin=8&data="
                + PageHelper.encode(trackUrl(request, orderCode));
    }

    /** Dat san cac thuoc tinh QR cho JSP. */
    public static void apply(HttpServletRequest request, String orderCode) {
        request.setAttribute("trackUrl", trackUrl(request, orderCode));
        request.setAttribute("trackQrUrl", qrImageUrl(request, orderCode));
    }
}
