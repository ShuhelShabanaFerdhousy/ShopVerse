package com.shopverse.cart_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
		    .csrf(csrf -> csrf.disable())
		    
		    .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
		    
		    .authorizeHttpRequests(auth -> auth
		    		.requestMatchers(HttpMethod.GET, "/users/*/cart", "/users/*/cart/**").hasAnyRole("USER", "ADMIN")
		    		.requestMatchers(HttpMethod.POST, "/users/*/cart/**").hasAnyRole("USER", "ADMIN")
		    		.requestMatchers(HttpMethod.PATCH, "/users/*/cart/**").hasAnyRole("USER", "ADMIN")
		    		.requestMatchers(HttpMethod.DELETE, "/users/*/cart/**").hasAnyRole("USER", "ADMIN")
		    		.anyRequest().denyAll()
		    		)
		    
		    .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
		
		return http.build();
	}
	
	@Bean
	public JwtAuthenticationConverter jwtAuthenticationConverter() {
		JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
		
		authoritiesConverter.setAuthoritiesClaimName("roles");
		authoritiesConverter.setAuthorityPrefix("");
		
		JwtAuthenticationConverter authenticationConverter = new JwtAuthenticationConverter();
		
		authenticationConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
		
		return authenticationConverter;
	}
}
