package com.threadform.payment;

import java.math.BigDecimal;
import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("payments")
public record PaymentDocument(
		@Id String orderId,
		String transactionId,
		BigDecimal amount,
		String currency,
		String status,
		String cardBrand,
		String lastFour,
		int expiryMonth,
		int expiryYear,
		Instant createdAt) {
}
