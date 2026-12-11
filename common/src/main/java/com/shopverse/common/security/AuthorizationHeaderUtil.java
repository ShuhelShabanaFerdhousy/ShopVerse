package com.shopverse.common.security;

import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class AuthorizationHeaderUtil {
	
	private AuthorizationHeaderUtil() {
    }
	
	public static String getAuthorizationHeader() {
		if(!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
			return null;
		}
		
		return attributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
	}
}
