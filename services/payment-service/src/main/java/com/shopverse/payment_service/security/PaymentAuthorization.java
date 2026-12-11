package com.shopverse.payment_service.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.shopverse.payment_service.repository.PaymentRepository;

@Component
public class PaymentAuthorization {
	
	private final PaymentRepository paymentRepository;

    public PaymentAuthorization(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }
    
    private boolean isOwner(Long userId) {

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
    
    public boolean isPaymentOwnerById(Long paymentId) {
        return paymentRepository.findById(paymentId).map(payment -> isOwner(payment.getUserId())).orElse(true);
    }
    
    public boolean isPaymentOwnerByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId).map(payment -> isOwner(payment.getUserId())).orElse(true);
    }
}
