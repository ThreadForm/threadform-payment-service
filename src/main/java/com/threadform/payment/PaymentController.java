package com.threadform.payment;

import java.time.Instant;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

	private final PaymentRepository payments;

	public PaymentController(PaymentRepository payments) {
		this.payments = payments;
	}

	@PostMapping
	public PaymentDocument authorize(@Valid @RequestBody MockPaymentRequest request) {
		PaymentDocument existing = payments.findById(request.orderId()).orElse(null);
		if (existing != null) {
			if (!existing.amount().equals(request.amount()) || !existing.currency().equals(request.currency())) {
				throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment already exists with different details.");
			}
			return existing;
		}
		return payments.save(new PaymentDocument(
				request.orderId(),
				UUID.randomUUID().toString(),
				request.amount(),
				request.currency(),
				"MOCK_APPROVED",
				Instant.now()));
	}

	@GetMapping("/{orderId}")
	public PaymentDocument getPayment(@PathVariable String orderId) {
		return payments.findById(orderId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found."));
	}
}
