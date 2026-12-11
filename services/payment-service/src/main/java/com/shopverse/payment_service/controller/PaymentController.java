package com.shopverse.payment_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shopverse.common.enums.PaymentStatus;
import com.shopverse.payment_service.dto.PaymentRequest;
import com.shopverse.payment_service.dto.PaymentResponse;
import com.shopverse.payment_service.service.PaymentService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/payments")
@Validated
public class PaymentController {
	private final PaymentService paymentService;
	
	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}
	
	@PreAuthorize("@paymentAuthorization.isPaymentOwnerByOrderId(#request.orderId) or hasRole('ADMIN')")
	@PostMapping
    public ResponseEntity<PaymentResponse> processPayment(@P("request") @Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.processPayment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
	
	@PreAuthorize("@paymentAuthorization.isPaymentOwnerByOrderId(#orderId) or hasRole('ADMIN')")
	@GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponse> getPaymentsByOrderId(@P("orderId") @PathVariable Long orderId) {
		PaymentResponse response = paymentService.getPaymentsByOrderId(orderId);
        return ResponseEntity.ok(response);
    }
	
	@PreAuthorize("@paymentAuthorization.isPaymentOwnerById(#paymentId) or hasRole('ADMIN')")
	@GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPaymentById(@P("paymentId") @PathVariable Long paymentId) {
		PaymentResponse response = paymentService.getPaymentById(paymentId);
        return ResponseEntity.ok(response);
    }
	
	@PreAuthorize("hasRole('ADMIN')")
	@PatchMapping("/{paymentId}/status")
	public ResponseEntity<PaymentResponse> updatePaymentStatus(@P("paymentId") @PathVariable Long paymentId, @RequestParam PaymentStatus status) {
	    PaymentResponse response = paymentService.updatePaymentStatus(paymentId, status);
	    return ResponseEntity.ok(response);
	}
}
