package com.traceflow.traceflow.dto.monitoringevent;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Dados de saída de um evento de monitoramento.
 */
@Schema(description = "Representação de um evento de monitoramento registrado")
public record MonitoringEventResponse(
	@Schema(description = "UUID do evento de monitoramento", example = "7f8b1c2d-3e4f-4a5b-9c6d-1e2f3a4b5c6d")
	UUID uuid,

	@Schema(description = "UUID do dispositivo visitante associado", example = "550e8400-e29b-41d4-a716-446655440000")
	UUID visitorDeviceId,

	@Schema(description = "Identificador da sessão de navegação", example = "sess-123456")
	String sessionId,

	@Schema(description = "Tipo do evento capturado", example = "page_view")
	String eventType,

	@Schema(description = "URL da página onde o evento ocorreu", example = "https://app.traceflow.com/dashboard")
	String pageUrl,

	@Schema(description = "URL de origem (document.referrer)", example = "https://google.com")
	String referrer,

	@Schema(description = "Endereço IP do cliente no momento do evento", example = "192.168.0.10")
	String ipAddress,

	@Schema(description = "Localização do usuário no momento do evento")
	Map<String, Object> location,

	@Schema(description = "Demais dados da requisição capturados no evento")
	Map<String, Object> requestData,

	@Schema(description = "Data e hora em que o evento ocorreu no cliente")
	Instant occurredAt,

	@Schema(description = "Data e hora de persistência no servidor")
	Instant createdAt
) {}
