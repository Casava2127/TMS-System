package vn.vnpt.message;

/**
 * Kho message hiển thị chuẩn (tiếng Việt) cho ApiResult.
 */
public class Message {

    public static final String SUCCESS = "Thành công";
    public static final String VALIDATION_ERROR = "Dữ liệu đầu vào không hợp lệ";
    public static final String SQL_INJECTION = "Tham số đầu vào không đúng định dạng.";
    public static final String UNAUTHORIZED = "Phiên đăng nhập không hợp lệ hoặc đã hết hạn";
    public static final String FORBIDDEN = "Bạn không có quyền thực hiện thao tác này";
    public static final String INTERNAL_ERROR = "Đã có lỗi xảy ra, vui lòng thử lại sau";

    private Message() {
    }
}
