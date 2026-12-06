package com.threadform.payment;

import java.time.Instant;
import java.time.YearMonth;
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
		YearMonth expiry = YearMonth.of(request.expiryYear(), request.expiryMonth());
		if (expiry.isBefore(YearMonth.now())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The mock card has expired.");
		}
		String paymentStatus = request.mockOutcome() == MockPaymentOutcome.APPROVE
				? "MOCK_APPROVED"
				: "MOCK_DECLINED";
		PaymentDocument existing = payments.findById(request.orderId()).orElse(null);
		if (existing != null) {
			if (!existing.amount().equals(request.amount()) || !existing.currency().equals(request.currency())) {
				throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment already exists with different details.");
			}
			if ("MOCK_APPROVED".equals(existing.status())) {
				return existing;
			}
			if ("MOCK_DECLINED".equals(existing.status())) {
				if ("MOCK_DECLINED".equals(paymentStatus)) {
					return existing;
				}
				return payments.save(createPayment(request, paymentStatus));
			}
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment is in an unsupported state.");
		}
		return payments.save(createPayment(request, paymentStatus));
	}

	@GetMapping("/{orderId}")
	public PaymentDocument getPayment(@PathVariable String orderId) {
		return payments.findById(orderId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found."));
	}

	private PaymentDocument createPayment(MockPaymentRequest request, String paymentStatus) {
		return new PaymentDocument(
				request.orderId(),
				UUID.randomUUID().toString(),
				request.amount(),
				request.currency(),
				paymentStatus,
				request.cardBrand(),
				request.lastFour(),
				request.expiryMonth(),
				request.expiryYear(),
				Instant.now());
	}
}
