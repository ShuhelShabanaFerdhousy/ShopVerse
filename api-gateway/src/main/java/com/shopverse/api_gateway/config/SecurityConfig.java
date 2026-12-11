package com.shopverse.api_gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

import reactor.core.publisher.Mono;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
	
	@Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
		return http
				.csrf(csrf -> csrf.disable())
				
				.securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
				
				.authorizeExchange(exchanges -> exchanges
						.pathMatchers(HttpMethod.POST, "/users").permitAll()
						.pathMatchers(HttpMethod.POST, "/auth/login").permitAll()
						.pathMatchers(HttpMethod.GET, "/products", "/products/**").permitAll()
						.pathMatchers("/users/*/cart", "/users/*/cart/**").hasAnyRole("USER", "ADMIN")
						.pathMatchers("/users/**").hasAnyRole("USER", "ADMIN")
						.pathMatchers(HttpMethod.POST, "/products/**").hasRole("ADMIN")
						.pathMatchers(HttpMethod.PATCH, "/products/**").hasRole("ADMIN")
						.pathMatchers(HttpMethod.PATCH, "/orders/**").hasRole("ADMIN")
                        .pathMatchers("/orders/**").hasAnyRole("USER", "ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/payments/**").hasRole("ADMIN")
                        .pathMatchers("/payments/**").hasAnyRole("USER", "ADMIN")
                        .anyExchange().denyAll())
				
				.oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
				
				.build();
	}
	
	@Bean
    public Converter<Jwt, Mono<AbstractAuthenticationToken>> jwtAuthenticationConverter() {
		JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
		
		authoritiesConverter.setAuthoritiesClaimName("roles");
        authoritiesConverter.setAuthorityPrefix("");
        
        JwtAuthenticationConverter jwtConverter = new JwtAuthenticationConverter();
        
        jwtConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        
        return new ReactiveJwtAuthenticationConverterAdapter(jwtConverter);
	}
}
