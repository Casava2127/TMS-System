package vn.vnpt.database;

import vn.vnpt.message.ErrorCode;

/**
 * Ngoại lệ bọc lỗi nghiệp vụ từ Stored Procedure (SIGNAL) — A.6.1.
 * DbContext bắt SQLException, bóc mã lỗi theo dấu ':' rồi ném ra lớp này.
 */
public class AppSqlException extends RuntimeException {

    private String errorCode = ErrorCode.SQL_EXCEPTION;
    private String messageDetail;

    public AppSqlException(String message) {
        super(message);
        this.messageDetail = message;
    }

    public AppSqlException(String message, Throwable cause) {
        super(message, cause);
        this.messageDetail = message;
    }

    public AppSqlException(String errorCode, String message, String messageDetail) {
        super(message);
        this.errorCode = errorCode;
        this.messageDetail = messageDetail;
    }


    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getMessageDetail() {
        return messageDetail;
    }

    /**
     * Bọc SQLException từ MySQL. SP báo lỗi nghiệp vụ bằng
     * {@code SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'MA_LOI: mô tả'}.
     * Bóc mã lỗi nghiệp vụ theo dấu ':' đầu tiên (nếu có).
     */
    public AppSqlException(Exception e) {
        super(e != null ? e.getMessage() : null, e);
        String msg = e != null ? e.getMessage() : null;
        this.messageDetail = msg;
        if (msg != null && msg.contains(":")) {
            String prefix = msg.substring(0, msg.indexOf(':')).trim();
            // Chỉ coi là mã lỗi nghiệp vụ khi phần trước ':' ngắn gọn, không chứa khoảng trắng
            if (!prefix.isEmpty() && !prefix.contains(" ")) {
                this.errorCode = prefix;
                this.messageDetail = msg.substring(msg.indexOf(':') + 1).trim();
            }
        }
    }


    public void setMessageDetail(String messageDetail) {
        this.messageDetail = messageDetail;
    }
}
