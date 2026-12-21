package controller;

import java.math.BigDecimal;

/**
 * Tao link anh ma QR chuyen khoan theo chuan VietQR (NAPAS 247) qua dich vu img.vietqr.io.
 * Khach mo app ngan hang bat ky, quet ma la tu dien san STK, so tien va noi dung chuyen khoan.
 *
 * >>> DOI 3 THONG SO BEN DUOI THANH TAI KHOAN NGAN HANG THAT CUA GARA <<<
 * BANK_ID: ma ngan hang (MB, VCB, TCB, ACB, BIDV, ICB = VietinBank, VBA = Agribank...)
 */
public final class PaymentQr {

    public static final String BANK_ID = "MB";
    public static final String ACCOUNT_NO = "0901000001";
    public static final String ACCOUNT_NAME = "AUTOGARAGE PRO";

    private PaymentQr() {
    }

    /**
     * @param amount  so tien can thanh toan (VND)
     * @param content noi dung chuyen khoan, nen dung ma phieu / ma hoa don de doi soat
     */
    public static String imageUrl(BigDecimal amount, String content) {
        long money = amount == null ? 0 : amount.max(BigDecimal.ZERO).longValue();
        return baseUrl(content) + "&amount=" + money;
    }

    /** Link QR chua co so tien - trang web tu noi them "&amount=..." khi thu ngan nhap giam gia. */
    public static String baseUrl(String content) {
        return "https://img.vietqr.io/image/" + BANK_ID + "-" + ACCOUNT_NO + "-compact2.png"
                + "?accountName=" + PageHelper.encode(ACCOUNT_NAME)
                + "&addInfo=" + PageHelper.encode(content);
    }
}
