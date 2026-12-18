package com.traceflow.traceflow.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.traceflow.traceflow.dto.ErrorResponse;

/**
 * Tratamento centralizado de exceções da API REST.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler({ UserNotFoundException.class, VisitorDeviceNotFoundException.class })
	public ResponseEntity<ErrorResponse> onMissingResource(RuntimeException ex) {
		return errorOf(HttpStatus.NOT_FOUND, ex.getMessage());
	}

	@ExceptionHandler(DuplicateEmailException.class)
	public ResponseEntity<ErrorResponse> onEmailConflict(DuplicateEmailException ex) {
		return errorOf(HttpStatus.CONFLICT, ex.getMessage());
	}

	@ExceptionHandler(InvalidUserDataException.class)
	public ResponseEntity<ErrorResponse> onValidationFailure(InvalidUserDataException ex) {
		return errorOf(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	@ExceptionHandler({ InvalidMonitoringEventDataException.class, InvalidVisitorDeviceDataException.class, InvalidAuthDataException.class })
	public ResponseEntity<ErrorResponse> onMonitoringValidationFailure(RuntimeException ex) {
		return errorOf(HttpStatus.BAD_REQUEST, ex.getMessage());
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<ErrorResponse> onInvalidCredentials(InvalidCredentialsException ex) {
		return errorOf(HttpStatus.UNAUTHORIZED, ex.getMessage());
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ErrorResponse> onInvalidPathArgument(MethodArgumentTypeMismatchException ex) {
		return errorOf(HttpStatus.BAD_REQUEST, "Parâmetro '" + ex.getName() + "' possui valor inválido");
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorResponse> onUnreadablePayload(HttpMessageNotReadableException ex) {
		return errorOf(HttpStatus.BAD_REQUEST, "Corpo da requisição ausente ou malformado");
	}

	private ResponseEntity<ErrorResponse> errorOf(HttpStatus status, String detail) {
		return ResponseEntity.status(status)
			.body(new ErrorResponse(status.value(), status.getReasonPhrase(), detail));
	}
}
