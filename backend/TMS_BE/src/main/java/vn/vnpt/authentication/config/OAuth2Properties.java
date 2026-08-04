package vn.vnpt.authentication.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * OAuth2 properties define properties for OAuth2-based microservices.
 */
@Component
//@ConfigurationProperties(prefix = "oauth2", ignoreUnknownFields = false)
public class OAuth2Properties {
    private WebClientConfiguration webClientConfiguration = new WebClientConfiguration();

    private SignatureVerification signatureVerification = new SignatureVerification();

    public WebClientConfiguration getWebClientConfiguration() {
        return webClientConfiguration;
    }

    public SignatureVerification getSignatureVerification() {
        return signatureVerification;
    }

    // phục v client
    //WebClientConfiguration: clientId, secret, session,… → dùng khi service làm Client (đi xin token gọi service khác).
    public static class WebClientConfiguration {
    	//Chứa các tham số dành cho WebClient (client HTTP) khi giao tiếp với Authorization Server
    	@Value("${oauth2.oauth.clientId}")
        private String clientId;
    	
    	@Value("${oauth2.oauth.secret}")
        private String secret;
        /**
         * Holds the session timeout in seconds for non-remember-me sessions.
         * After so many seconds of inactivity, the session will be terminated.
         * Only checked during token refresh, so long access token validity may
         * delay the session timeout accordingly.
         */
        private int sessionTimeoutInSeconds = 1800;
        /**
         * Defines the cookie domain. If specified, cookies will be set on this domain.
         * If not configured, then cookies will be set on the top-level domain of the
         * request you sent, i.e. if you send a request to <code>app1.your-domain.com</code>,
         * then cookies will be set <code>on .your-domain.com</code>, such that they
         * are also valid for <code>app2.your-domain.com</code>.
         */
        private String cookieDomain;

        public String getClientId() {
            return clientId;
        }

        public void setClientId(String clientId) {
            this.clientId = clientId;
        }

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public int getSessionTimeoutInSeconds() {
            return sessionTimeoutInSeconds;
        }

        public void setSessionTimeoutInSeconds(int sessionTimeoutInSeconds) {
            this.sessionTimeoutInSeconds = sessionTimeoutInSeconds;
        }

        public String getCookieDomain() {
            return cookieDomain;
        }

        public void setCookieDomain(String cookieDomain) {
            this.cookieDomain = cookieDomain;
        }
    }
 // phục vụ Resource server
    //SignatureVerification: thông tin để lấy public key → dùng khi service làm Resource Server (verify token từ request).
    //public key dùng ể xác thưc token
    public static class SignatureVerification {
        /**
         * Maximum refresh rate for public keys in ms.
         * We won't fetch new public keys any faster than that to avoid spamming UAA in case
         * we receive a lot of "illegal" tokens.
         */
        //hứa tham số liên quan đến việc xác minh chữ ký token JWT
        private long publicKeyRefreshRateLimit = 10 * 1000L;
        /**
         * Maximum TTL for the public key in ms.
         * The public key will be fetched again from UAA if it gets older than that.
         * That way, we make sure that we get the newest keys always in case they are updated there.
         */
        private long ttl = 24 * 60 * 60 * 1000L;
        /**
         * Endpoint where to retrieve the public key used to verify token signatures.
         */
        @Value("${oauth2.oauth.publicKeyEndpointUri}")
        private String publicKeyEndpointUri; //Công dụng: Khi nhận được một request kèm token JWT, Resource Server cần xác minh chữ ký token đó. Để làm vậy, nó phải biết public key của Authorization Server

        public long getPublicKeyRefreshRateLimit() {
            return publicKeyRefreshRateLimit;
        }

        public void setPublicKeyRefreshRateLimit(long publicKeyRefreshRateLimit) {
            this.publicKeyRefreshRateLimit = publicKeyRefreshRateLimit;
        }

        public long getTtl() {
            return ttl;
        }

        public void setTtl(long ttl) {
            this.ttl = ttl;
        }

        public String getPublicKeyEndpointUri() {
            return publicKeyEndpointUri;
        }

        public void setPublicKeyEndpointUri(String publicKeyEndpointUri) {
            this.publicKeyEndpointUri = publicKeyEndpointUri;
        }
    }
}
//Public key → dùng để kiểm tra chữ ký số của token JWT.
//Mục đích: xác nhận token này thực sự do Authorization Server cấp và không bị thay đổi trên đường truyền.
//→ Đây là việc của Resource Server (dịch vụ nhận token từ request).
//
//Client ID + Secret → là “chứng minh thư” của chính microservice.
//Mục đích: để microservice (với vai trò Client) tự xác thực với Authorization Server và xin cấp một token mới cho mình.
//→ Dùng khi service cần gọi sang service khác (machine-to-machine).

