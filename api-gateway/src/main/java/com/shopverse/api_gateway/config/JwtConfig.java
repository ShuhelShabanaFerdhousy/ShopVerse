package com.shopverse.api_gateway.config;

import java.io.InputStream;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPublicKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;

@Configuration
public class JwtConfig {
	
	@Value("${shopverse.jwt.public-key-location}")
	private Resource publicKeyResource;
	
	@Bean
    public ReactiveJwtDecoder jwtDecoder() throws Exception {
		CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");

        X509Certificate certificate;

        try (InputStream inputStream = publicKeyResource.getInputStream()) {
            certificate = (X509Certificate) certificateFactory.generateCertificate(inputStream);
        }

        RSAPublicKey publicKey = (RSAPublicKey) certificate.getPublicKey();

        NimbusReactiveJwtDecoder jwtDecoder = NimbusReactiveJwtDecoder.withPublicKey(publicKey).build();

        OAuth2TokenValidator<Jwt> defaultValidator = JwtValidators.createDefaultWithIssuer("shopverse-user-service");

        jwtDecoder.setJwtValidator(defaultValidator);

        return jwtDecoder;
	}
}
