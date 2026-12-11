package com.shopverse.product_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
		    .csrf(csrf -> csrf.disable())
		    
		    .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
		    
		    .authorizeHttpRequests(auth -> auth
		    		.requestMatchers(HttpMethod.GET, "/products", "/products/**").permitAll()
		    		.requestMatchers(HttpMethod.POST, "/products", "/products/**").hasRole("ADMIN")
		    		.requestMatchers(HttpMethod.PATCH, "/products", "/products/**").hasRole("ADMIN")
		    		.anyRequest().denyAll()
		    		)
		    
		    .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
		
		return http.build();
	}
	
	@Bean
	public JwtAuthenticationConverter jwtAuthenticationConverter() {
		JwtGrantedAuthoritiesConverter authorititesConverter = new JwtGrantedAuthoritiesConverter();
		
		authorititesConverter.setAuthoritiesClaimName("roles");
		authorititesConverter.setAuthorityPrefix("");
		
		JwtAuthenticationConverter authenticationConverter = new JwtAuthenticationConverter();
		
		authenticationConverter.setJwtGrantedAuthoritiesConverter(authorititesConverter);
		
		return authenticationConverter;
	}
}
