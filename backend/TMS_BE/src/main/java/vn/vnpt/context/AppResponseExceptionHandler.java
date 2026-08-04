package vn.vnpt.context;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.exc.InputCoercionException;
import com.fasterxml.jackson.databind.JsonMappingException.Reference;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import vn.vnpt.database.AppSqlException;
import vn.vnpt.message.ApiResult;
import vn.vnpt.message.ErrorCode;
import vn.vnpt.message.Message;
import vn.vnpt.message.ModelValidation;

import javax.validation.UnexpectedTypeException;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Xử lý ngoại lệ toàn cục (A.6.8) — @ControllerAdvice.
 * Mọi lỗi luôn được chuẩn hoá về format {@link ApiResult}, không lộ stacktrace.
 */
@ControllerAdvice
public class AppResponseExceptionHandler extends ResponseEntityExceptionHandler {

    static final String THAM_SO = "Tham số";
    private static final Logger logger = LoggerFactory.getLogger(AppResponseExceptionHandler.class);

    /** Tiện ích build ApiResult lỗi theo format chuẩn. */
    private ApiResult error(HttpStatus status, String errorCode, String message, String messageDetail) {
        ApiResult apiResult = new ApiResult();
        apiResult.setError(status, errorCode, message, messageDetail);
        return apiResult;
    }

    @ExceptionHandler({ Exception.class })
    public ResponseEntity<Object> handleAll(Exception ex, WebRequest request) {
        logger.error("Unhandled exception.", ex);
        ApiResult apiResult = error(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.INTERNAL_ERROR,
                Message.INTERNAL_ERROR, ex.getMessage());
        return new ResponseEntity<>(apiResult, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatus status, WebRequest request) {

        Map<String, String> errors = new HashMap<>();
        Class<?> parameterClazz = ex.getParameter().getParameterType();

        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            String fieldName = fieldError.getField();
            try {
                Field field = parameterClazz.getDeclaredField(fieldName);
                fieldName = Optional.ofNullable(field.getAnnotation(JsonProperty.class))
                        .map(JsonProperty::value)
                        .orElseGet(field::getName);
            } catch (NoSuchFieldException e) {
                logger.error("NoSuchFieldException occurred while processing field error.", e);
            }
            errors.put(fieldName, fieldError.getDefaultMessage());
        }
        ApiResult apiResult = error(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR,
                Message.VALIDATION_ERROR, null);
        apiResult.setData(errors);
        logger.error("Method argument validation failed.", ex);
        return new ResponseEntity<>(apiResult, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex, HttpHeaders headers,
            HttpStatus status, WebRequest request) {
        String msg = "Giá trị " + ex.getValue() + " không đúng định dạng (" + ex.getRequiredType() + ").";
        if (ex instanceof MethodArgumentTypeMismatchException) {
            MethodArgumentTypeMismatchException e = (MethodArgumentTypeMismatchException) ex;
            msg = THAM_SO + " " + e.getName() + " (" + e.getValue() + ") không đúng định dạng ("
                    + e.getRequiredType() + ").";
        }
        ApiResult apiResult = error(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR,
                Message.VALIDATION_ERROR, msg);
        return new ResponseEntity<>(apiResult, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(MissingServletRequestParameterException ex,
            HttpHeaders headers, HttpStatus status, WebRequest request) {
        ApiResult apiResult = error(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR,
                Message.VALIDATION_ERROR, "Không tìm thấy tham số " + ex.getParameterName());
        return new ResponseEntity<>(apiResult, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleNoHandlerFoundException(NoHandlerFoundException ex, HttpHeaders headers,
            HttpStatus status, WebRequest request) {
        ApiResult apiResult = error(HttpStatus.NOT_FOUND, ErrorCode.INTERNAL_ERROR,
                Message.INTERNAL_ERROR, ex.getMessage());
        return new ResponseEntity<>(apiResult, new HttpHeaders(), HttpStatus.NOT_FOUND);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
            HttpHeaders headers, HttpStatus status, WebRequest request) {
        ApiResult apiResult = error(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR,
                Message.VALIDATION_ERROR, null);
        Throwable mostSpecificCause = ex.getMostSpecificCause();

        if (mostSpecificCause instanceof InvalidFormatException) {
            InvalidFormatException invalidFormatException = (InvalidFormatException) mostSpecificCause;
            StringBuilder msg = new StringBuilder();
            List<Reference> paths = invalidFormatException.getPath();
            for (Reference path : paths) {
                if (path.getFieldName() != null)
                    msg.append(THAM_SO).append(" ").append(path.getFieldName()).append(": ")
                            .append(ModelValidation.INVALID).append(".");
            }
            apiResult.setMessageDetail(msg.toString());
        } else if (mostSpecificCause instanceof InputCoercionException) {
            InputCoercionException inputCoercionException = (InputCoercionException) mostSpecificCause;
            try {
                apiResult.setMessageDetail(THAM_SO + " " + inputCoercionException.getProcessor().getCurrentName()
                        + " (" + inputCoercionException.getProcessor().getText() + ") không đúng định dạng ("
                        + inputCoercionException.getTargetType().toString() + ").");
            } catch (IOException e) {
                apiResult.setMessageDetail(inputCoercionException.getOriginalMessage());
            }
        } else if (mostSpecificCause instanceof JsonParseException) {
            JsonParseException jsonParseException = (JsonParseException) mostSpecificCause;
            try {
                apiResult.setMessageDetail("Định dạng JSON lỗi tham số "
                        + jsonParseException.getProcessor().getCurrentName() + ".");
            } catch (IOException e) {
                apiResult.setMessageDetail(jsonParseException.getOriginalMessage());
            }
        } else {
            String message = ex.getMessage();
            if (message != null && message.startsWith("Required request body is missing"))
                message = "Nội dung yêu cầu bắt buộc trong body bị thiếu.";
            apiResult.setMessageDetail(message);
        }
        return new ResponseEntity<>(apiResult, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = { IllegalArgumentException.class, IllegalStateException.class })
    protected ResponseEntity<Object> handleConflict(RuntimeException ex, WebRequest request) {
        ApiResult apiResult = error(HttpStatus.CONFLICT, ErrorCode.INTERNAL_ERROR,
                Message.INTERNAL_ERROR, ex.getMessage());
        return new ResponseEntity<>(apiResult, new HttpHeaders(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler({ UnexpectedTypeException.class })
    public ResponseEntity<Object> handleUnexpectedTypeException(Exception ex, WebRequest request) {
        ApiResult apiResult = error(HttpStatus.BAD_REQUEST, ErrorCode.VALIDATION_ERROR,
                Message.VALIDATION_ERROR, ex.getMessage());
        return new ResponseEntity<>(apiResult, new HttpHeaders(), HttpStatus.BAD_REQUEST);
    }

    /** Lỗi nghiệp vụ do SP SIGNAL → BSS-00009491, HTTP 400 (A.6.3). */
    @ExceptionHandler({ AppSqlException.class })
    public ResponseEntity<Object> appSQLExceptionHandler(AppSqlException ex, WebRequest request) {
        logger.error("Business (SP SIGNAL) exception.", ex);
        ApiResult apiResult = new ApiResult();
        apiResult.setException(ex);
        return new ResponseEntity<>(apiResult, new HttpHeaders(), apiResult.getHttpStatus());
    }
}
