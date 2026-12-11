package com.shopverse.user_service.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.shopverse.user_service.entity.User;
import com.shopverse.user_service.repository.UserRepository;
import com.shopverse.user_service.enums.UserStatus;

@Service
public class CustomUserDetailsService implements UserDetailsService {
	private final UserRepository userRepository;
	
	public CustomUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}
	
	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		User user = userRepository.findByEmail(email).orElseThrow(() ->  new UsernameNotFoundException("Invalid email or password"));
		
		boolean accountLocked = user.getUserStatus() == UserStatus.BLOCKED;
		boolean accountDisabled = user.getUserStatus() != UserStatus.ACTIVE && user.getUserStatus() != UserStatus.BLOCKED;
		
		return org.springframework.security.core.userdetails.User
				.withUsername(user.getEmail())
				.password(user.getPassword())
				.authorities("ROLE_" + user.getUserRole().name())
				.accountLocked(accountLocked)
				.disabled(accountDisabled)
				.build();
	}
}
