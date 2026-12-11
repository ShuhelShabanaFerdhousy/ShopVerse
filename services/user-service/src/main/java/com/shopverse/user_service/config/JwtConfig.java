package com.shopverse.user_service.config;

import java.io.InputStream;
import java.security.KeyStore;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

@Configuration
public class JwtConfig {
	
	@Value("${shopverse.jwt.keystore-location}")
	private String keystoreLocation;
	
	@Value("${shopverse.jwt.keystore-password}")
	private String keystorePassword;
	
	@Value("${shopverse.jwt.key-alias}")
	private String keyAlias;
	
	private KeyStore loadKeyStore(ResourceLoader resourceLoader) throws Exception {
		Resource resource = resourceLoader.getResource(keystoreLocation);
		KeyStore keyStore = KeyStore.getInstance("PKCS12");
		
		try (InputStream inputStream = resource.getInputStream()) {
			keyStore.load(inputStream, keystorePassword.toCharArray());
		}
		
		return keyStore;
	}
	
	@Bean
	public RSAPrivateKey rsaPrivateKey(ResourceLoader resourceLoader) throws Exception {
		KeyStore keyStore = loadKeyStore(resourceLoader);
		return (RSAPrivateKey) keyStore.getKey(keyAlias, keystorePassword.toCharArray());
	}
	
	@Bean
	public RSAPublicKey rsaPublicKey(ResourceLoader resourceLoader) throws Exception {
		KeyStore keyStore = loadKeyStore(resourceLoader);
		return (RSAPublicKey) keyStore.getCertificate(keyAlias).getPublicKey();
	}
	
	@Bean
	public JwtEncoder jwtEncoder(RSAPrivateKey privateKey, RSAPublicKey publicKey) {
		RSAKey rsaKey = new RSAKey.Builder(publicKey)
				.privateKey(privateKey)
				.keyID(keyAlias)
				.build();
		
		JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(rsaKey));
		
		return new NimbusJwtEncoder(jwkSource);
	}
	
	@Bean
    public JwtDecoder jwtDecoder(RSAPublicKey publicKey) {
        return NimbusJwtDecoder.withPublicKey(publicKey).build();
    }
}
