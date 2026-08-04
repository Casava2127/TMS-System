package vn.vnpt.message;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

/**
 * Lớp vỏ cơ sở cho mọi response (A.6.3).
 * khung chẩn cho kequatra ve la thanh cong hay loi
 * apiresult chi them 1 thu là kiem loi sql va them ngan dâta
 */
//Response = khung chung cho cả thành công lẫn lỗi. ApiResult kế thừa khung đó để (1) thêm ngăn data đựng dữ liệu, và (2) có sẵn hàm setException() để dịch lỗi DB vào đúng khung — chứ không tự đi kiểm lỗi
public class Response {

    @JsonProperty("error")
    private String error;

    @JsonProperty("error_code")
    private String errorCode;

    @JsonProperty("message")
    private String message;

    @JsonProperty("message_detail")
    private String messageDetail;

    @JsonProperty("request_id")
    private String requestId;

    /** HTTP status thật để build ResponseEntity (không serialize ra JSON). */
    private transient HttpStatus httpStatus = HttpStatus.OK;

    public Response() {
        this.httpStatus = HttpStatus.OK;
        this.error = String.valueOf(HttpStatus.OK.value());
        this.errorCode = ErrorCode.SUCCESS;
        this.message = Message.SUCCESS;
        this.requestId = UUID.randomUUID().toString();
    }

    /** Đặt trạng thái lỗi đồng bộ (http + error_code + message + chi tiết). */
    public void setError(HttpStatus status, String errorCode, String message, String messageDetail) {
        this.httpStatus = status;
        this.error = String.valueOf(status.value());
        this.errorCode = errorCode;
        this.message = message;
        this.messageDetail = messageDetail;
    }

    @JsonIgnore
    public ResponseEntity<? extends Response> getResponseEntity() {
        return new ResponseEntity<>(this, httpStatus);
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMessageDetail() {
        return messageDetail;
    }

    public void setMessageDetail(String messageDetail) {
        this.messageDetail = messageDetail;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    @JsonIgnore
    public HttpStatus getHttpStatus() {
        return httpStatus;
    }

    public void setHttpStatus(HttpStatus httpStatus) {
        this.httpStatus = httpStatus;
    }
}
