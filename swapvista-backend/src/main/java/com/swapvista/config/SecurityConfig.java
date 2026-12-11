package com.swapvista.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swapvista.dto.CommonApiResponse;
import com.swapvista.filter.JwtAuthFilter;
import com.swapvista.utility.Constants.UserRole;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	@Autowired
	private JwtAuthFilter authFilter;

	@Value("${com.swapvista.cors.allowed-origins:http://localhost:3000}")
	private String allowedOrigins;

	@Bean
	public UserDetailsService userDetailsService() {
		return new CustomUserDetailsService();
	}

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		List<String> origins = Arrays.stream(allowedOrigins.split(","))
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.toList();
		configuration.setAllowedOrigins(origins);
		configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Requested-With"));
		configuration.setAllowCredentials(true);
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		ObjectMapper objectMapper = new ObjectMapper();

		http.csrf(csrf -> csrf.disable())
				.cors(cors -> cors.configurationSource(corsConfigurationSource()))
				.exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, authException) -> {
					response.setStatus(HttpStatus.UNAUTHORIZED.value());
					response.setContentType(MediaType.APPLICATION_JSON_VALUE);
					CommonApiResponse body = CommonApiResponse.builder()
							.responseMessage("Unauthorized: valid authentication token required")
							.isSuccess(false)
							.build();
					response.getWriter().write(objectMapper.writeValueAsString(body));
				}))
				.authorizeHttpRequests(auth -> auth
						// Public auth, WebSocket handshake & documentation endpoints
						.requestMatchers("/api/user/login", "/api/user/register", "/api/user/refresh").permitAll()
						.requestMatchers("/ws/**").permitAll()
						.requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

						// Public read-only catalog & auction browsing endpoints
						.requestMatchers(HttpMethod.GET,
								"/api/category/fetch/all",
								"/api/product/browse",
								"/api/product/fetch",
								"/api/product/fetch/**",
								"/api/product/search",
								"/api/product/search/**",
								"/api/product/offer/fetch/product",
								"/api/product/*")
						.permitAll()

						// ADMIN endpoints
						.requestMatchers(
								"/api/admin/**",
								"/api/user/admin/register",
								"/api/user/delete/seller",
								"/api/user/fetch/role-wise",
								"/api/user/update/status",
								"/api/order/fetch/all",
								"/api/category/add",
								"/api/category/update",
								"/api/category/delete")
						.hasAuthority(UserRole.ROLE_ADMIN.value())

						// SELLER / CUSTOMER product-listing & fulfillment endpoints (customers can also list items)
						.requestMatchers(
								"/api/product/add",
								"/api/product/update/detail",
								"/api/product/update/image",
								"/api/product/delete",
								"/api/order/fetch/seller-wise",
								"/api/order/update/status")
						.hasAnyAuthority(UserRole.ROLE_SELLER.value(), UserRole.ROLE_CUSTOMER.value(), UserRole.ROLE_ADMIN.value())

						// CUSTOMER endpoints
						.requestMatchers(
								"/api/product/offer/add",
								"/api/product/offer/fetch/user",
								"/api/product/offer/id",
								"/api/order/fetch/user-wise",
								"/api/user/update/wallet")
						.hasAuthority(UserRole.ROLE_CUSTOMER.value())

						// Any other endpoint requires authentication
						.anyRequest().authenticated())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

		http.addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
		authenticationProvider.setUserDetailsService(userDetailsService());
		authenticationProvider.setPasswordEncoder(passwordEncoder());
		return authenticationProvider;
	}

	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}

}
