package com.alertsystem.multitenant_alert.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Global CORS configuration for cross-origin requests from the Angular frontend.
 * Required when the Angular app (http://localhost:4200) calls the Spring Boot API
 * (http://localhost:8080) - browsers enforce same-origin policy and block requests
 * without proper CORS headers.
 */
@Configuration
public class CorsConfig {

	private static final String ALLOWED_ORIGIN = "http://localhost:4200";

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration config = new CorsConfiguration();

		// Allow Angular dev server origin - browser sends Origin header, server must echo it back
		// in Access-Control-Allow-Origin for the response to be accepted
		config.setAllowedOrigins(List.of(ALLOWED_ORIGIN));

		// Allow all HTTP methods including OPTIONS (preflight)
		// Preflight: Browser sends OPTIONS before actual request to check if CORS allows it
		config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));

		// Allow all request headers - needed for Authorization: Bearer <token> and custom headers
		config.setAllowedHeaders(List.of("*"));

		// Allow credentials (cookies, auth headers) - required when using allowCredentials in Angular
		// When true, Access-Control-Allow-Origin cannot be "*"; must be specific origin
		config.setAllowCredentials(true);

		// Optional: Expose specific response headers to frontend (e.g. custom headers)
		// config.setExposedHeaders(List.of("Authorization"));

		// Apply this config to all API paths
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);

		return source;
	}
}
