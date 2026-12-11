package com.shopverse.order_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;

import com.shopverse.common.security.AuthorizationHeaderUtil;

import feign.RequestInterceptor;

@Configuration
public class FeignClientConfig {
	
	@Bean
	public RequestInterceptor authorizationHeaderRequestInterceptor() {
		return requestTemplate -> {
			String authorization = AuthorizationHeaderUtil.getAuthorizationHeader();
			
			if(authorization != null && !authorization.isBlank()) {
				requestTemplate.header(HttpHeaders.AUTHORIZATION, authorization);
			}
		};
	}
}
