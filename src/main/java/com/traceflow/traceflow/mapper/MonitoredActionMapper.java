package com.traceflow.traceflow.mapper;

import org.springframework.stereotype.Component;

import com.traceflow.traceflow.dto.action.MonitoredActionResponse;
import com.traceflow.traceflow.dto.action.SdkMonitoredActionResponse;
import com.traceflow.traceflow.entity.MonitoredAction;

@Component
public class MonitoredActionMapper {

	public MonitoredActionResponse toResponse(MonitoredAction action) {
		return new MonitoredActionResponse(
			action.getUuid(),
			action.getApiKeyId(),
			action.getName(),
			action.getTriggerType(),
			action.getSelector(),
			action.getUrlPattern(),
			action.isActive(),
			action.getCreatedAt(),
			action.getUpdatedAt()
		);
	}

	public SdkMonitoredActionResponse toSdkResponse(MonitoredAction action) {
		return new SdkMonitoredActionResponse(
			action.getUuid(),
			action.getName(),
			action.getTriggerType(),
			action.getSelector(),
			action.getUrlPattern()
		);
	}
}
