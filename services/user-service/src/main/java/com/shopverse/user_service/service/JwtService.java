package com.shopverse.user_service.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.stereotype.Service;

import com.shopverse.user_service.entity.User;
import com.shopverse.user_service.repository.UserRepository;

@Service
public class JwtService {
	private final JwtEncoder jwtEncoder;
	private final UserRepository userRepository;
	
	@Value("${shopverse.jwt.token-validity}")
    private long tokenValidity;
	
	public JwtService(JwtEncoder jwtEncoder, UserRepository userRepository) {
        this.jwtEncoder = jwtEncoder;
        this.userRepository = userRepository;
    }
	
	public String generateToken(Authentication authentication) {
		Instant issuedAt = Instant.now();
		Instant expiresAt = issuedAt.plus(tokenValidity, ChronoUnit.SECONDS);
		
		User user = userRepository.findByEmail(authentication.getName()).orElseThrow(() -> new UsernameNotFoundException("User not found"));
		
		List<String> roles = authentication.getAuthorities()
				.stream()
				.map(GrantedAuthority::getAuthority)
				.toList();
		
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer("shopverse-user-service")
				.issuedAt(issuedAt)
				.expiresAt(expiresAt)
				.subject(user.getId().toString())
				.claim("roles", roles)
				.build();
		
		JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
		
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims))
				.getTokenValue();
	}
}
