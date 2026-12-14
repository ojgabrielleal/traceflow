package com.traceflow.traceflow.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

/**
 * Propriedades de configuração para emissão e validação de tokens JWT.
 */
@Component
@ConfigurationProperties(prefix = "jwt")
@Getter
@Setter
public class JwtProperties {

	private String issuer;
	private TokenProperties access = new TokenProperties();
	private TokenProperties refresh = new TokenProperties();

	@Getter
	@Setter
	public static class TokenProperties {

		private String secret;
		private long expirationMs;
	}
}
