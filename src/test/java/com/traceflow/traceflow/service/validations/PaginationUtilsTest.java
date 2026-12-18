package com.traceflow.traceflow.service.validations;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.traceflow.traceflow.exception.InvalidMonitoringEventDataException;

class PaginationUtilsTest {

	private static final Set<String> ALLOWED_FIELDS = Set.of("createdAt", "eventType");

	@Test
	void shouldUseDefaultPageSizeAndDescendingSortWhenParametersAreNull() {
		Pageable pageable = PaginationUtils.buildPageable(
			null,
			null,
			null,
			ALLOWED_FIELDS,
			"createdAt",
			InvalidMonitoringEventDataException::new
		);

		assertEquals(PaginationUtils.DEFAULT_PAGE, pageable.getPageNumber());
		assertEquals(PaginationUtils.DEFAULT_SIZE, pageable.getPageSize());
		assertEquals(Sort.Direction.DESC, pageable.getSort().getOrderFor("createdAt").getDirection());
	}

	@Test
	void shouldParseCustomSortFieldAndAscendingDirection() {
		Pageable pageable = PaginationUtils.buildPageable(
			2,
			50,
			"eventType,asc",
			ALLOWED_FIELDS,
			"createdAt",
			InvalidMonitoringEventDataException::new
		);

		assertEquals(2, pageable.getPageNumber());
		assertEquals(50, pageable.getPageSize());
		assertEquals(Sort.Direction.ASC, pageable.getSort().getOrderFor("eventType").getDirection());
	}

	@Test
	void shouldThrowWhenPageIsNegative() {
		assertThrows(
			InvalidMonitoringEventDataException.class,
			() -> PaginationUtils.buildPageable(-1, 20, null, ALLOWED_FIELDS, "createdAt", InvalidMonitoringEventDataException::new)
		);
	}

	@Test
	void shouldThrowWhenSizeIsOutOfBounds() {
		assertThrows(
			InvalidMonitoringEventDataException.class,
			() -> PaginationUtils.buildPageable(0, 0, null, ALLOWED_FIELDS, "createdAt", InvalidMonitoringEventDataException::new)
		);
		assertThrows(
			InvalidMonitoringEventDataException.class,
			() -> PaginationUtils.buildPageable(0, 101, null, ALLOWED_FIELDS, "createdAt", InvalidMonitoringEventDataException::new)
		);
	}

	@Test
	void shouldThrowWhenSortFieldOrDirectionIsInvalid() {
		assertThrows(
			InvalidMonitoringEventDataException.class,
			() -> PaginationUtils.buildPageable(0, 20, "unknownField,desc", ALLOWED_FIELDS, "createdAt", InvalidMonitoringEventDataException::new)
		);
		assertThrows(
			InvalidMonitoringEventDataException.class,
			() -> PaginationUtils.buildPageable(0, 20, "createdAt,sideways", ALLOWED_FIELDS, "createdAt", InvalidMonitoringEventDataException::new)
		);
	}

	@Test
	void shouldValidateDateRangeCorrectly() {
		Instant start = Instant.parse("2026-12-01T00:00:00Z");
		Instant end = Instant.parse("2026-12-10T00:00:00Z");

		assertDoesNotThrow(() -> PaginationUtils.validateDateRange(start, end, InvalidMonitoringEventDataException::new));
		assertThrows(
			InvalidMonitoringEventDataException.class,
			() -> PaginationUtils.validateDateRange(end, start, InvalidMonitoringEventDataException::new)
		);
	}
}
