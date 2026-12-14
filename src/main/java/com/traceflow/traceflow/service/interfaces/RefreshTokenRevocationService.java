package com.traceflow.traceflow.service.interfaces;

import java.time.Duration;

/**
 * Contrato para revogação e verificação de refresh tokens invalidados no logout.
 */
public interface RefreshTokenRevocationService {

	void revoke(String refreshToken, Duration ttl);

	boolean isRevoked(String refreshToken);
}
