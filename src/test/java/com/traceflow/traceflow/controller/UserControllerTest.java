package com.traceflow.traceflow.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.traceflow.traceflow.dto.CreateUserRequest;
import com.traceflow.traceflow.dto.UpdateUserRequest;
import com.traceflow.traceflow.dto.UserResponse;
import com.traceflow.traceflow.entity.UserStatus;
import com.traceflow.traceflow.exception.DuplicateEmailException;
import com.traceflow.traceflow.exception.InvalidUserDataException;
import com.traceflow.traceflow.exception.UserNotFoundException;
import com.traceflow.traceflow.service.UserService;

@WebMvcTest(UserController.class)
class UserControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UserService userService;

	@Test
	void indexShouldDelegateToServiceAndReturnUsersWithoutSensitiveFields() throws Exception {
		UUID uuid = UUID.randomUUID();
		Instant now = Instant.parse("2026-11-27T22:00:00Z");
		UserResponse user = new UserResponse(
			uuid,
			"alice@traceflow.com",
			"Alice",
			"Silva",
			UserStatus.ACTIVE,
			now,
			now
		);

		when(userService.index())
			.thenReturn(List.of(user));

		mockMvc.perform(get("/api/users"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].uuid").value(uuid.toString()))
			.andExpect(jsonPath("$[0].email").value("alice@traceflow.com"))
			.andExpect(jsonPath("$[0].firstName").value("Alice"))
			.andExpect(jsonPath("$[0].lastName").value("Silva"))
			.andExpect(jsonPath("$[0].status").value("ACTIVE"))
			.andExpect(jsonPath("$[0].createdAt").value(now.toString()))
			.andExpect(jsonPath("$[0].updatedAt").value(now.toString()))
			.andExpect(jsonPath("$[0].password").doesNotExist())
			.andExpect(jsonPath("$[0].id").doesNotExist());

		verify(userService).index();
	}

	@Test
	void storeShouldDelegateToServiceAndReturnCreatedUser() throws Exception {
		UUID uuid = UUID.randomUUID();
		Instant now = Instant.parse("2026-11-27T22:00:00Z");
		UserResponse response = new UserResponse(
			uuid,
			"carla@traceflow.com",
			"Carla",
			"Mendes",
			UserStatus.ACTIVE,
			now,
			now
		);

		when(userService.store(any(CreateUserRequest.class)))
			.thenReturn(response);

		String body = """
			{
			  "email": "carla@traceflow.com",
			  "password": "strong-password",
			  "firstName": "Carla",
			  "lastName": "Mendes"
			}
			""";

		mockMvc.perform(post("/api/users")
			.contentType(MediaType.APPLICATION_JSON)
			.content(body)
		)
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.uuid").value(uuid.toString()))
			.andExpect(jsonPath("$.email").value("carla@traceflow.com"))
			.andExpect(jsonPath("$.firstName").value("Carla"))
			.andExpect(jsonPath("$.lastName").value("Mendes"))
			.andExpect(jsonPath("$.status").value("ACTIVE"))
			.andExpect(jsonPath("$.password").doesNotExist())
			.andExpect(jsonPath("$.id").doesNotExist());

		verify(userService).store(new CreateUserRequest(
			"carla@traceflow.com",
			"strong-password",
			"Carla",
			"Mendes"
		));
	}

	@Test
	void storeShouldReturnConflictWhenEmailAlreadyExists() throws Exception {
		when(userService.store(any(CreateUserRequest.class)))
			.thenThrow(new DuplicateEmailException("dup@traceflow.com"));

		String body = """
			{
			  "email": "dup@traceflow.com",
			  "password": "strong-password",
			  "firstName": "Diego",
			  "lastName": "Lima"
			}
			""";

		mockMvc.perform(post("/api/users")
			.contentType(MediaType.APPLICATION_JSON)
			.content(body)
		)
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void storeShouldReturnBadRequestWhenPayloadIsInvalid() throws Exception {
		when(userService.store(any(CreateUserRequest.class)))
			.thenThrow(new InvalidUserDataException("Campo 'email' é obrigatório"));

		String body = """
			{
			  "email": "",
			  "password": "strong-password",
			  "firstName": "Diego",
			  "lastName": "Lima"
			}
			""";

		mockMvc.perform(post("/api/users")
			.contentType(MediaType.APPLICATION_JSON)
			.content(body)
		)
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400));
	}

	@Test
	void storeShouldReturnBadRequestWhenJsonIsMalformed() throws Exception {
		mockMvc.perform(post("/api/users")
			.contentType(MediaType.APPLICATION_JSON)
			.content("{invalid-json")
		)
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.error").value("Bad Request"))
			.andExpect(jsonPath("$.message").isNotEmpty());
	}

	@Test
	void updateShouldDelegateToServiceAndReturnUpdatedUser() throws Exception {
		UUID uuid = UUID.randomUUID();
		Instant createdAt = Instant.parse("2026-11-27T21:00:00Z");
		Instant updatedAt = Instant.parse("2026-11-27T22:00:00Z");
		UserResponse response = new UserResponse(
			uuid,
			"updated@traceflow.com",
			"Updated",
			"User",
			UserStatus.INACTIVE,
			createdAt,
			updatedAt
		);

		when(userService.update(eq(uuid), any(UpdateUserRequest.class)))
			.thenReturn(response);

		String body = """
			{
			  "email": "updated@traceflow.com",
			  "firstName": "Updated",
			  "lastName": "User",
			  "status": "INACTIVE"
			}
			""";

		mockMvc.perform(put("/api/users/{uuid}", uuid)
			.contentType(MediaType.APPLICATION_JSON)
			.content(body)
		)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.uuid").value(uuid.toString()))
			.andExpect(jsonPath("$.email").value("updated@traceflow.com"))
			.andExpect(jsonPath("$.status").value("INACTIVE"))
			.andExpect(jsonPath("$.password").doesNotExist())
			.andExpect(jsonPath("$.id").doesNotExist());

		verify(userService).update(uuid, new UpdateUserRequest(
			"updated@traceflow.com",
			"Updated",
			"User",
			UserStatus.INACTIVE
		));
	}

	@Test
	void updateShouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
		UUID missingUuid = UUID.randomUUID();

		when(userService.update(eq(missingUuid), any(UpdateUserRequest.class)))
			.thenThrow(new UserNotFoundException(missingUuid));

		String body = """
			{
			  "email": "updated@traceflow.com",
			  "firstName": "Updated",
			  "lastName": "User",
			  "status": "ACTIVE"
			}
			""";

		mockMvc.perform(put("/api/users/{uuid}", missingUuid)
			.contentType(MediaType.APPLICATION_JSON)
			.content(body)
		)
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void updateShouldReturnConflictWhenEmailBelongsToAnotherUser() throws Exception {
		UUID uuid = UUID.randomUUID();

		when(userService.update(eq(uuid), any(UpdateUserRequest.class)))
			.thenThrow(new DuplicateEmailException("taken@traceflow.com"));

		String body = """
			{
			  "email": "taken@traceflow.com",
			  "firstName": "Updated",
			  "lastName": "User",
			  "status": "ACTIVE"
			}
			""";

		mockMvc.perform(put("/api/users/{uuid}", uuid)
			.contentType(MediaType.APPLICATION_JSON)
			.content(body)
		)
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void updateShouldReturnBadRequestWhenPayloadOrUuidIsInvalid() throws Exception {
		UUID uuid = UUID.randomUUID();

		when(userService.update(eq(uuid), any(UpdateUserRequest.class)))
			.thenThrow(new InvalidUserDataException("Campo 'email' possui formato inválido"));

		String body = """
			{
			  "email": "invalid",
			  "firstName": "Updated",
			  "lastName": "User",
			  "status": "ACTIVE"
			}
			""";

		mockMvc.perform(put("/api/users/{uuid}", uuid)
			.contentType(MediaType.APPLICATION_JSON)
			.content(body)
		)
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400));

		mockMvc.perform(put("/api/users/not-a-uuid")
			.contentType(MediaType.APPLICATION_JSON)
			.content(body)
		)
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400));
	}

	@Test
	void deleteShouldDelegateToServiceAndReturnNoContent() throws Exception {
		UUID uuid = UUID.randomUUID();

		doNothing().when(userService).delete(uuid);

		mockMvc.perform(delete("/api/users/{uuid}", uuid))
			.andExpect(status().isNoContent());

		verify(userService).delete(uuid);
	}

	@Test
	void deleteShouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
		UUID missingUuid = UUID.randomUUID();

		doThrow(new UserNotFoundException(missingUuid)).when(userService).delete(missingUuid);

		mockMvc.perform(delete("/api/users/{uuid}", missingUuid))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void deleteShouldReturnBadRequestWhenUuidIsMalformed() throws Exception {
		mockMvc.perform(delete("/api/users/not-a-uuid"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400));
	}
}
