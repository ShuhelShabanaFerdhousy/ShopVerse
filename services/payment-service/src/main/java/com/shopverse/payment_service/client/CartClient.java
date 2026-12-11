package com.shopverse.payment_service.client;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.shopverse.common.security.AuthorizationHeaderUtil;
import com.shopverse.payment_service.exception.CartNotFoundException;
import com.shopverse.payment_service.exception.CartServiceUnavailableException;

@Component
public class CartClient {
	private final WebClient webClient;

	public CartClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.build();
    }

    public void clearCart(Long userId) {
    	
    	String authorization = AuthorizationHeaderUtil.getAuthorizationHeader();
    	
        try {
            webClient.delete()
                    .uri("http://cart-service/users/{userId}/cart/items", userId)
                    .headers(headers -> {
                    	if (authorization != null && !authorization.isBlank()) {
                    		headers.set(HttpHeaders.AUTHORIZATION, authorization);
                    	}
                    })
                    .retrieve()
                    .onStatus(status -> status.value() == 404, response -> response.bodyToMono(String.class).map(error -> new CartNotFoundException("Cart not found for user: " + userId)))
                    .onStatus(status -> status.is5xxServerError(), response -> response.bodyToMono(String.class).map(error -> new CartServiceUnavailableException("Cart service unavailable")))
                    .bodyToMono(Void.class)
                    .block();
        } catch (CartNotFoundException | CartServiceUnavailableException ex) {
            throw ex;
        } catch (WebClientRequestException ex) {
            throw new CartServiceUnavailableException("Cart service is unreachable");
        } catch (WebClientResponseException ex) {
            throw new CartServiceUnavailableException("Cart service returned an unexpected response: " + ex.getStatusCode());
        }
    }
}
