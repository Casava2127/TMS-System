package vn.vnpt.common;

/**
 * Định dạng chuỗi dùng chung — phục vụ custom validator @StringDate/@StringDateTime (A.6.10).
 * MySQL map ngày dạng String: yyyy-MM-dd[ HH:mm:ss].
 */
public final class Patterns {

    private Patterns() {
    }

    public static final String YYYYMMDD = "yyyy-MM-dd";
    public static final String YYYYMMDDHHMMSS = "yyyy-MM-dd HH:mm:ss";
}
