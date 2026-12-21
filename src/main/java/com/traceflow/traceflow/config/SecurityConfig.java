package com.traceflow.traceflow.config;

import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final JwtAuthenticationFilter jwtAuthenticationFilter;
	private final ObjectProvider<MonitoringIngestionFilter> monitoringIngestionFilterProvider;

	@Value("${cors.allowed-origins:http://localhost:3000,http://localhost:5173}")
	private List<String> allowedOrigins;

	@Value("${cors.allowed-methods:GET,POST,PUT,PATCH,DELETE,OPTIONS}")
	private List<String> allowedMethods;

	@Value("${cors.allowed-headers:Authorization,Content-Type,Accept,Origin,X-Requested-With,X-API-Key}")
	private List<String> allowedHeaders;

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.cors(Customizer.withDefaults())
			.csrf(AbstractHttpConfigurer::disable)
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(authorize -> authorize
				.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
				.requestMatchers(
					"/swagger-ui/**",
					"/swagger-ui.html",
					"/v3/api-docs/**",
					"/actuator/health",
					"/api/auth/login",
					"/api/auth/renew",
					"/api/auth/logout",
					"/api/auth/forgot-password",
					"/api/auth/reset-password"
				).permitAll()
				.requestMatchers(HttpMethod.POST, "/api/monitoring-events").permitAll()
				.requestMatchers(HttpMethod.GET, "/api/monitored-actions/sdk").permitAll()
				.anyRequest().authenticated()
			)
			.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		MonitoringIngestionFilter monitoringIngestionFilter = monitoringIngestionFilterProvider.getIfAvailable();

		if (monitoringIngestionFilter != null) {
			http.addFilterBefore(monitoringIngestionFilter, JwtAuthenticationFilter.class);
		}

		return http.build();
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOrigins(allowedOrigins);
		configuration.setAllowedMethods(allowedMethods);
		configuration.setAllowedHeaders(allowedHeaders);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);

		return source;
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
