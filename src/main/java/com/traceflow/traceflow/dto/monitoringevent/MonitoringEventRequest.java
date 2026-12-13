package com.traceflow.traceflow.dto.monitoringevent;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import com.traceflow.traceflow.dto.visitordevice.VisitorDeviceRequest;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Dados de entrada para registro de um evento de monitoramento.
 */
@Schema(description = "Payload para registro de um evento de monitoramento")
public record MonitoringEventRequest(
	@Schema(description = "UUID do dispositivo visitante já registrado (opcional quando visitorDevice é informado)", example = "550e8400-e29b-41d4-a716-446655440000")
	UUID visitorDeviceId,

	@Schema(description = "Dados do dispositivo visitante para busca por deviceToken ou cadastro automático")
	VisitorDeviceRequest visitorDevice,

	@Schema(description = "Identificador da sessão de navegação", example = "sess-123456")
	String sessionId,

	@Schema(description = "Tipo do evento capturado", example = "page_view", requiredMode = Schema.RequiredMode.REQUIRED)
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
	Instant occurredAt
) {}
