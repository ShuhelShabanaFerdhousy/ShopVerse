package com.shopverse.order_service.client;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.shopverse.common.security.AuthorizationHeaderUtil;
import com.shopverse.order_service.dto.UserResponse;
import com.shopverse.order_service.exception.UserNotFoundException;
import com.shopverse.order_service.exception.UserServiceUnavailableException;

import reactor.core.publisher.Mono;

@Component
public class UserClient {
	
	private final WebClient webClient;
	
	public UserClient(WebClient.Builder webClientBuilder) {
		this.webClient = webClientBuilder.build();
	}

    public UserResponse getUserById(Long id) {
    	
    	String authorization = AuthorizationHeaderUtil.getAuthorizationHeader();
    	
        try {
            return webClient.get()
            		.uri("http://user-service/users/{id}", id)
            		.headers(headers -> {
                    	if (authorization != null && !authorization.isBlank()) {
                    		headers.set(HttpHeaders.AUTHORIZATION, authorization);
                    	}
                    })
                    .retrieve()
                    .onStatus(status -> status.value() == 404, response -> Mono.error(new UserNotFoundException("User not found: " + id)))
                    .onStatus(status -> status.is5xxServerError(), response -> response.bodyToMono(String.class).map(err -> new UserServiceUnavailableException("User service unavailable")))
                    .bodyToMono(UserResponse.class)
                    .block();
        } catch (UserNotFoundException | UserServiceUnavailableException ex) {
			throw ex;
		} catch (WebClientRequestException ex) {
			throw new UserServiceUnavailableException("User service is unreachable");
		} catch (WebClientResponseException ex) {
			throw new UserServiceUnavailableException("User service returned an unexpected response: " + ex.getStatusCode());
		}
    }
}
