package com.shopverse.user_service.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class UserAuthorization {
	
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
}
