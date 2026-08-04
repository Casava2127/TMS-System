package vn.vnpt.authentication;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import vn.vnpt.common.errorcode.ErrorCode;
import vn.vnpt.common.exception.model.ApiError;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
//nơi xử lý lỗi xác thực (Authentication Error) trong Spring Security
//user
//2
//		|
//		3
//		| Bearer Token
//4
//		v
//5
//		Spring Security
//6
//		|
//		7
//		| kiểm tra token
//8
//		|
//		9
//		+---- Token đúng ----> Order Service
//10
//		|
//		11
//		+---- Token sai -----> AuthExceptionEntryPoint
public class AuthExceptionEntryPoint implements AuthenticationEntryPoint {

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) throws IOException, ServletException {
		ApiError apiError = new ApiError(HttpStatus.UNAUTHORIZED, ErrorCode.IDG_00000401, authException.getMessage());
		response.setContentType("application/json");
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		try {
			ObjectMapper mapper = new ObjectMapper();
			mapper.writeValue(response.getOutputStream(), apiError);
		} catch (Exception e) {
			throw new ServletException();

		}
	}

}
