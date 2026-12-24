//package vn.vnpt.security;
//
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpStatus;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//
//import org.springframework.web.cors.CorsConfiguration;
//import vn.vnpt.message.ApiResult;
//import vn.vnpt.message.Message;
//
//import java.util.Arrays;
//
//@Configuration
//public class SecurityConfig extends WebSecurityConfigurerAdapter {
//
//	private static final String[] AUTH_WHITELIST = {
//			// -- Swagger UI v2
//			"/v2/api-docs", "/swagger-resources", "/swagger-resources/**", "/configuration/ui",
//			"/configuration/security", "/swagger-ui.html", "/webjars/**",
//			// -- Swagger UI v3 (OpenAPI)
//			"/v3/api-docs/**", "/swagger-ui/**",
//			// other public endpoints of your API may be appended to this array
//			"/login", "/actuator/health" };
//
//	@Override
//	protected void configure(HttpSecurity http) throws Exception {
//		http.csrf().disable().authorizeRequests()
//				// No need authentication.
//				.antMatchers("/").permitAll() //
//				.antMatchers(AUTH_WHITELIST).permitAll()
//				// Need authentication.
//				.anyRequest().authenticated().and()
//				.addFilterBefore(new AuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
//		http.exceptionHandling().authenticationEntryPoint((request, response, e) -> {
//			ApiResult apiResult = new ApiResult(Message.Codes.BSS_00000403);
//			apiResult.setMessageDetail(e.getMessage());
//			apiResult.setError(String.valueOf(HttpStatus.FORBIDDEN.value()));
//			ObjectMapper mapper = new ObjectMapper();
//			response.setContentType("application/json;charset=UTF-8");
//			response.setStatus(HttpStatus.FORBIDDEN.value());
//			response.getWriter().write(mapper.writeValueAsString(apiResult));
//		});
//	}
//}
package vn.vnpt.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import vn.vnpt.message.ApiResult;
import vn.vnpt.message.ErrorCode;
import vn.vnpt.message.Message;

import java.util.Arrays;
@Configuration
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private static final String[] AUTH_WHITELIST = {
            // -- Swagger UI v2
            "/v2/api-docs", "/swagger-resources", "/swagger-resources/**", "/configuration/ui",
            "/configuration/security", "/swagger-ui.html", "/webjars/**",
            // -- Swagger UI v3 (OpenAPI)
            "/v3/api-docs/**", "/swagger-ui/**",
            // other public endpoints of your API may be appended to this array
            "/login", "/actuator/health",
            // TEST hạ tầng: mở tạm để verify luồng bằng Postman/Swagger (bỏ khi bật OAuth2 đầy đủ).
            // Khi chạy production với Keycloak: gỡ các dòng nghiệp vụ dưới để endpoint yêu cầu JWT.
            "/danh-muc/**", "/hoc-vien/**", "/giao-vien/**", "/khoa-hoc/**", "/lop-hoc/**",
            "/dang-ky/**", "/hoc-phi/**", "/diem-danh/**", "/diem-thi/**", "/chung-chi/**" };

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.cors() //  Bật CORS trong Spring Security
                .and()
                .csrf().disable().authorizeRequests()
                // No need authentication.

                .antMatchers("/").permitAll() //
//                .antMatchers("/api/**").permitAll()
                .antMatchers(AUTH_WHITELIST).permitAll()
                // Need authentication.
                .anyRequest().authenticated().and()
                .addFilterBefore(new AuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        http.exceptionHandling().authenticationEntryPoint((request, response, e) -> {
            ApiResult apiResult = new ApiResult();
            apiResult.setError(HttpStatus.FORBIDDEN, ErrorCode.FORBIDDEN, Message.FORBIDDEN, e.getMessage());
            ObjectMapper mapper = new ObjectMapper();
            response.setContentType("application/json;charset=UTF-8");
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.getWriter().write(mapper.writeValueAsString(apiResult));
        });
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(Arrays.asList("http://localhost:8080"));
        config.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE", "OPTIONS"
        ));
        config.setAllowedHeaders(Arrays.asList("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
