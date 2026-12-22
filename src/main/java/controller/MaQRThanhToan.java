package controller;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Properties;

// tạo mã QR chuyển khoản
public final class MaQRThanhToan {

    private static final Properties CAU_HINH = docCauHinh();

    public static final String NGAN_HANG = CAU_HINH.getProperty("bank.id", "MB").trim();
    public static final String SO_TAI_KHOAN = CAU_HINH.getProperty("bank.account", "0000000000").trim();
    public static final String TEN_TAI_KHOAN = CAU_HINH.getProperty("bank.name", "AUTOGARAGE").trim();

    private MaQRThanhToan() {
    }

    // đọc tài khoản nhận tiền từ thanhtoan.properties
    private static Properties docCauHinh() {
        Properties p = new Properties();
        try (InputStream in = MaQRThanhToan.class.getClassLoader().getResourceAsStream("thanhtoan.properties")) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return p;
    }

    // link QR có số tiền
    public static String linkAnh(BigDecimal soTien, String noiDung) {
        long dinhDangTien = soTien == null ? 0 : soTien.max(BigDecimal.ZERO).longValue();
        return linkCoBan(noiDung) + "&amount=" + dinhDangTien;
    }

    // link QR chưa có số tiền
    public static String linkCoBan(String noiDung) {
        return "https://img.vietqr.io/image/" + NGAN_HANG + "-" + SO_TAI_KHOAN + "-compact2.png"
                + "?accountName=" + PhanTrang.maHoa(TEN_TAI_KHOAN)
                + "&addInfo=" + PhanTrang.maHoa(noiDung);
    }
}
