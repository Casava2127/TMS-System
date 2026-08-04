package vn.vnpt.message;

/**
 * Kho mã lỗi chuẩn hoá toàn hệ thống (tiền tố BSS- giống dự án gốc).
 */
public class ErrorCode {

    /** Thành công. */
    public static final String SUCCESS = "BSS-00000000";

    /** Lỗi nghiệp vụ do Stored Procedure SIGNAL / AppSqlException. */
    public static final String SQL_EXCEPTION = "BSS-00009491";

    /** Lỗi validate dữ liệu đầu vào (@Valid). */
    public static final String VALIDATION_ERROR = "BSS-00009400";

    /** Phát hiện SQL Injection. */
    public static final String SQL_INJECTION = "BSS-00009490";

    /** Chưa xác thực / token sai, hết hạn. */
    public static final String UNAUTHORIZED = "BSS-00009401";

    /** Không đủ quyền truy cập. */
    public static final String FORBIDDEN = "BSS-00009403";

    /** Lỗi hệ thống không xác định. */
    public static final String INTERNAL_ERROR = "BSS-00009500";

    private ErrorCode() {
    }
}
