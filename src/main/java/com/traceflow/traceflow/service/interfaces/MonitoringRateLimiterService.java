package com.traceflow.traceflow.service.interfaces;

/**
 * Contrato para controle de taxa de requisições (rate limiting) na ingestão de eventos de monitoramento.
 */
public interface MonitoringRateLimiterService {

	/**
	 * Verifica se o identificador do cliente ainda está dentro do limite de requisições da janela atual.
	 */
	boolean isAllowed(String clientKey);
}
