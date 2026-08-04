package vn.vnpt.message;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import vn.vnpt.database.AppSqlException;

/**
 * Response chuẩn toàn hệ thống (A.6.3): vỏ Response + trường data nghiệp vụ.
 */
public class ApiResult extends Response {

    @JsonProperty("data")
    private Object data;

    public ApiResult() {
        super();
    }

    /** Gán dữ liệu nghiệp vụ → giữ nguyên trạng thái thành công. */
    public void setData(Object data) {
        this.data = data;
    }

    public Object getData() {
        return data;
    }

    /** Lỗi nghiệp vụ do SP SIGNAL: error_code = BSS-00009491, HTTP 400. */
    public void setException(AppSqlException e) {
        setError(HttpStatus.BAD_REQUEST,
                e.getErrorCode() != null ? e.getErrorCode() : ErrorCode.SQL_EXCEPTION,
                e.getMessage(),
                e.getMessageDetail());
        this.data = null;
    }

    @Override
    @JsonIgnore
    public ResponseEntity<ApiResult> getResponseEntity() {
        return new ResponseEntity<>(this, getHttpStatus());
    }
}
