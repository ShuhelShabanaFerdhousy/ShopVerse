package com.shopverse.order_service.client;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.shopverse.common.security.AuthorizationHeaderUtil;
import com.shopverse.order_service.dto.CartResponse;
import com.shopverse.order_service.exception.CartNotFoundException;
import com.shopverse.order_service.exception.CartServiceUnavailableException;

import reactor.core.publisher.Mono;

@Component
public class CartClient {
	private final WebClient webClient;
	
	public CartClient(WebClient.Builder webClientBuilder) {
		this.webClient = webClientBuilder.build();
	}
	
	public CartResponse getCartByUserId(Long id) {
		String authorization = AuthorizationHeaderUtil.getAuthorizationHeader();
		
		try {
			return webClient.get()
					.uri("http://cart-service/users/{id}/cart", id)
					.headers(headers -> {
                    	if (authorization != null && !authorization.isBlank()) {
                    		headers.set(HttpHeaders.AUTHORIZATION, authorization);
                    	}
                    })
					.retrieve()
					.onStatus(status -> status.value() == 404, response -> Mono.error(new CartNotFoundException("Cart not found for user: " + id)))
					.onStatus(status -> status.is5xxServerError(), response -> response.bodyToMono(String.class).map(error ->new CartServiceUnavailableException("Cart service unavailable") ))
					.bodyToMono(CartResponse.class)
					.block();
		} catch (CartNotFoundException | CartServiceUnavailableException ex) {
            throw ex;
        } catch (WebClientRequestException ex) {
            throw new CartServiceUnavailableException("Cart service is unreachable");
        } catch (WebClientResponseException ex) {
            throw new CartServiceUnavailableException("Cart service returned an unexpected response: " + ex.getStatusCode());
        }
	}
	
	public void clearCart(Long userId) {
		String authorization = AuthorizationHeaderUtil.getAuthorizationHeader();
		
	    try {
	    	webClient.delete()
            .uri("http://cart-service/users/{id}/cart/items", userId)
            .headers(headers -> {
            	if (authorization != null && !authorization.isBlank()) {
            		headers.set(HttpHeaders.AUTHORIZATION, authorization);
            	}
            })
            .retrieve()
            .bodyToMono(Void.class)
            .block();
	    } catch (WebClientRequestException ex) {
            throw new CartServiceUnavailableException("Cart service is unreachable");
        } catch (WebClientResponseException ex) {
            throw new CartServiceUnavailableException("Cart service returned an unexpected response: " + ex.getStatusCode());
        }
	}
}
