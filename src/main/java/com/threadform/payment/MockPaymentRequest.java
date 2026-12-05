package com.threadform.payment;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MockPaymentRequest(
		@NotBlank String orderId,
		@NotNull @DecimalMin("0.01") BigDecimal amount,
		@NotBlank String currency) {
}
