package com.traceflow.traceflow.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springdoc.core.configuration.SpringDocConfiguration;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springdoc.webmvc.core.configuration.SpringDocWebMvcConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.traceflow.traceflow.config.OpenApiConfig;
import com.traceflow.traceflow.service.UserService;

@WebMvcTest(
	controllers = UserController.class,
	properties = "springdoc.api-docs.enabled=true"
)
@Import(OpenApiConfig.class)
@EnableConfigurationProperties(SpringDocConfigProperties.class)
@ImportAutoConfiguration({
	SpringDocConfiguration.class,
	SpringDocWebMvcConfiguration.class
})
class UserControllerOpenApiTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UserService userService;

	@Test
	void shouldExposeGlobalMetadataAndUsersTag() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.info.title").value("TraceFlow API"))
			.andExpect(jsonPath("$.info.version").value("v1"))
			.andExpect(jsonPath("$.info.description").value("API do TraceFlow"))
			.andExpect(jsonPath("$.tags[?(@.name == 'Usuários')].description").value(not(emptyOrNullString())));
	}

	@Test
	void shouldDocumentAllUserEndpointsWithSuccessResponses() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.paths['/api/users'].get.summary").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.paths['/api/users'].get.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.paths['/api/users'].get.responses['200'].description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.paths['/api/users'].post.summary").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.paths['/api/users'].post.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.paths['/api/users'].post.responses['201'].description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.paths['/api/users/{uuid}'].put.summary").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.paths['/api/users/{uuid}'].put.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.paths['/api/users/{uuid}'].put.parameters[0].name").value("uuid"))
			.andExpect(jsonPath("$.paths['/api/users/{uuid}'].put.parameters[0].description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.paths['/api/users/{uuid}'].put.responses['200'].description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.paths['/api/users/{uuid}'].delete.summary").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.paths['/api/users/{uuid}'].delete.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.paths['/api/users/{uuid}'].delete.parameters[0].name").value("uuid"))
			.andExpect(jsonPath("$.paths['/api/users/{uuid}'].delete.parameters[0].description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.paths['/api/users/{uuid}'].delete.responses['204'].description").value(not(emptyOrNullString())));
	}

	@Test
	void shouldDocumentErrorResponsesWithErrorResponseSchema() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.paths['/api/users'].post.responses['400'].content['application/json'].schema['$ref']").value(containsString("ErrorResponse")))
			.andExpect(jsonPath("$.paths['/api/users'].post.responses['409'].content['application/json'].schema['$ref']").value(containsString("ErrorResponse")))
			.andExpect(jsonPath("$.paths['/api/users/{uuid}'].put.responses['400'].content['application/json'].schema['$ref']").value(containsString("ErrorResponse")))
			.andExpect(jsonPath("$.paths['/api/users/{uuid}'].put.responses['404'].content['application/json'].schema['$ref']").value(containsString("ErrorResponse")))
			.andExpect(jsonPath("$.paths['/api/users/{uuid}'].put.responses['409'].content['application/json'].schema['$ref']").value(containsString("ErrorResponse")))
			.andExpect(jsonPath("$.paths['/api/users/{uuid}'].delete.responses['400'].content['application/json'].schema['$ref']").value(containsString("ErrorResponse")))
			.andExpect(jsonPath("$.paths['/api/users/{uuid}'].delete.responses['404'].content['application/json'].schema['$ref']").value(containsString("ErrorResponse")));
	}

	@Test
	void shouldDocumentDtoSchemasWithDescriptionsAndExamples() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.components.schemas.UserRequest.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.UserRequest.properties.email.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.UserRequest.properties.email.example").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.UserRequest.properties.password.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.UserRequest.properties.firstName.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.UserRequest.properties.lastName.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.UserRequest.properties.status.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.UserResponse.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.UserResponse.properties.uuid.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.UserResponse.properties.email.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.UserResponse.properties.firstName.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.UserResponse.properties.lastName.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.UserResponse.properties.status.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.UserResponse.properties.createdAt.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.UserResponse.properties.updatedAt.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.ErrorResponse.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.ErrorResponse.properties.status.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.ErrorResponse.properties.error.description").value(not(emptyOrNullString())))
			.andExpect(jsonPath("$.components.schemas.ErrorResponse.properties.message.description").value(not(emptyOrNullString())));
	}
}
