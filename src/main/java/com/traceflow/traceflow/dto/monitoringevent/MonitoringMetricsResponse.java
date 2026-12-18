package com.traceflow.traceflow.dto.monitoringevent;

import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Métricas agregadas de eventos de monitoramento.
 */
@Schema(description = "Resumo agregado de eventos de monitoramento")
public record MonitoringMetricsResponse(
	@Schema(description = "Total de eventos registrados no período", example = "420")
	long totalEvents,
	@Schema(description = "Total de dispositivos visitantes únicos no período", example = "85")
	long uniqueDevices,
	@Schema(description = "Total de sessões únicas no período", example = "130")
	long uniqueSessions,
	@Schema(description = "Contagem de eventos agrupada por eventType")
	Map<String, Long> eventsByType,
	@Schema(description = "Páginas mais acessadas no período")
	List<TopPageMetric> topPages
) {

	@Schema(description = "Métrica de acessos por página")
	public record TopPageMetric(
		@Schema(description = "URL da página", example = "https://app.traceflow.com/dashboard")
		String pageUrl,
		@Schema(description = "Quantidade de eventos registrados na página", example = "112")
		long count
	) {}
}
