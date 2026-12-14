package com.traceflow.traceflow.service.validations;

import org.springframework.stereotype.Component;

import com.traceflow.traceflow.exception.InvalidVisitorDeviceDataException;

/**
 * Componente responsável pelas validações de {@code VisitorDevice}.
 */
@Component
public class VisitorDeviceValidation {

	public String validateAndNormalizeToken(String deviceToken) {
		if (!hasText(deviceToken)) {
			throw new InvalidVisitorDeviceDataException("deviceToken é obrigatório");
		}

		return deviceToken.trim();
	}

	public boolean hasText(String value) {
		return value != null && !value.isBlank();
	}
}
