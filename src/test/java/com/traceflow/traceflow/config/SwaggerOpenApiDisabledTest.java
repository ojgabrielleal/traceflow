package com.traceflow.traceflow.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
	"springdoc.api-docs.enabled=false",
	"springdoc.swagger-ui.enabled=false"
})
@AutoConfigureMockMvc
class SwaggerOpenApiDisabledTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void shouldReturnNotFoundWhenSwaggerAndApiDocsAreDisabled() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
			.andExpect(status().isNotFound());

		mockMvc.perform(get("/swagger-ui.html"))
			.andExpect(status().isNotFound());
	}
}
