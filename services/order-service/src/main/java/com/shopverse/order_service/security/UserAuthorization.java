package com.shopverse.order_service.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.shopverse.order_service.repository.OrderRepository;

@Component
public class UserAuthorization {
	
	private final OrderRepository orderRepository;
	
	public UserAuthorization(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }
	
	public boolean isOwner(Long userId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        try {
            Long authenticatedUserId = Long.parseLong(authentication.getName());
            return authenticatedUserId.equals(userId);
        } catch (NumberFormatException ex) {
            return false;
        }
    }
	
	public boolean isOrderOwner(Long orderId) {
        return orderRepository.findById(orderId).map(order -> isOwner(order.getUserId())).orElse(true);
    }
}