package vn.vnpt.authentication.config;

import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.jwt.crypto.sign.RsaVerifier;
import org.springframework.security.jwt.crypto.sign.SignatureVerifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.Charset;
import java.util.Map;

/**
 * Client fetching the public key from UAA to create a SignatureVerifier.
 * dùng để lấy Public Key từ UAA/Keycloak rồi tạo SignatureVerifier để verify JWT token.
 * User
 * 2
 * |
 * 3
 * | JWT Token
 * 4
 * v
 * 5
 * Order Service
 * 6
 * |
 * 7
 * | cần Public Key để verify token
 * 8
 * v
 * 9
 * UAA / Keycloak
 *
 * Class UaaSignatureVerifierClient chính là thằng đi lấy Public Key.
 */
@Component
public class UaaSignatureVerifierClient implements OAuth2SignatureVerifierClient {
	private final Logger log = LoggerFactory.getLogger(UaaSignatureVerifierClient.class);
	protected final OAuth2Properties oAuth2Properties;

	@Value("${oauth2.oauth.clientId}")
	private String clientId;

	@Value("${oauth2.oauth.secret}")
	private String secret;

	@Value("${oauth2.oauth.publicKeyEndpointUri}")
	private String publicKeyEndpointUri;

	public UaaSignatureVerifierClient(DiscoveryClient discoveryClient,
			@Qualifier("loadBalancedRestTemplate") RestTemplate restTemplate, OAuth2Properties oAuth2Properties) {
		this.oAuth2Properties = oAuth2Properties;
		// Load available UAA servers
		discoveryClient.getServices(); //chỉ để ép Eureka/Discovery Client load danh sách service
	}

	/**
	 * Fetches the public key from the UAA.
	 *
	 * @return the public key used to verify JWT tokens; or null.
	 */
	@Override
	public SignatureVerifier getSignatureVerifier() throws Exception {
		try {

//			String key = (String) restTemplate.exchange(publicKeyEndpointUri, HttpMethod.GET,
//					new HttpEntity<Void>(createHeaders(clientId, secret)), Map.class).getBody().get("value");

			RestTemplate res = new RestTemplate();
			String key = (String) res.exchange(publicKeyEndpointUri, HttpMethod.GET,
					new HttpEntity<Void>(createHeaders(clientId, secret)), Map.class).getBody().get("value");
			return new RsaVerifier(key);
		} catch (IllegalStateException ex) {
			log.warn("could not contact UAA to get public key");
			return null;
		}
	}

	HttpHeaders createHeaders(String username, String password) {
		return new HttpHeaders() {
			/**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			{
				String auth = username + ":" + password;
				byte[] encodedAuth = Base64.encodeBase64(auth.getBytes(Charset.forName("US-ASCII")));
				String authHeader = "Basic " + new String(encodedAuth);
				set("Authorization", authHeader);
			}
		};
	}
}
