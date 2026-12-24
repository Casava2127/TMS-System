package vn.vnpt.vnptit.tms.service;

import vn.vnpt.context.AppRequestContext;

/**
 * Lấy tên người dùng hiện tại từ JWT (qua AppRequestContext) để ghi audit
 * ({@code nguoi_tao}, {@code nguoi_thu}, {@code nguoi_ky}) — A.6.9.
 * Trả về {@code "system"} khi không có token hợp lệ (vd gọi thử không gắn JWT).
 */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static String name() {
        try {
            String u = AppRequestContext.getCurrent().getUserName();
            return (u != null && !u.isEmpty()) ? u : "system";
        } catch (Exception e) {
            return "system";
        }
    }
}
