package com.threadform.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.YearMonth;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class PaymentControllerTests {

	private static final YearMonth EXPIRY = YearMonth.now().plusMonths(3);
	private final PaymentRepository payments = mock(PaymentRepository.class);
	private final PaymentController controller = new PaymentController(payments);

	@Test
	void recordsApprovedMockPayment() {
		when(payments.findById("order-1")).thenReturn(Optional.empty());
		when(payments.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

		PaymentDocument result = controller.authorize(request(MockPaymentOutcome.APPROVE));

		assertEquals("MOCK_APPROVED", result.status());
		assertEquals(new BigDecimal("25.00"), result.amount());
		assertEquals("4242", result.lastFour());
	}

	@Test
	void recordsDeclinedMockPayment() {
		when(payments.findById("order-1")).thenReturn(Optional.empty());
		when(payments.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

		PaymentDocument result = controller.authorize(request(MockPaymentOutcome.DECLINE));

		assertEquals("MOCK_DECLINED", result.status());
	}

	@Test
	void allowsRetryAfterDeclineWithDifferentOutcome() {
		when(payments.findById("order-1")).thenReturn(Optional.of(payment("MOCK_DECLINED")));
		when(payments.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

		PaymentDocument result = controller.authorize(request(MockPaymentOutcome.APPROVE));

		assertEquals("MOCK_APPROVED", result.status());
	}

	@Test
	void keepsAnExistingApprovedPaymentIdempotent() {
		when(payments.findById("order-1")).thenReturn(Optional.of(payment("MOCK_APPROVED")));

		PaymentDocument result = controller.authorize(request(MockPaymentOutcome.DECLINE));

		assertEquals("MOCK_APPROVED", result.status());
	}

	@Test
	void rejectsAnExpiredMockCard() {
		YearMonth expired = YearMonth.now().minusMonths(1);
		MockPaymentRequest request = new MockPaymentRequest(
				"order-1",
				new BigDecimal("25.00"),
				"USD",
				MockPaymentOutcome.APPROVE,
				"VISA",
				"4242",
				expired.getMonthValue(),
				expired.getYear());

		ResponseStatusException exception = assertThrows(
				ResponseStatusException.class,
				() -> controller.authorize(request));

		assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
	}

	private MockPaymentRequest request(MockPaymentOutcome outcome) {
		return new MockPaymentRequest(
				"order-1",
				new BigDecimal("25.00"),
				"USD",
				outcome,
				"VISA",
				"4242",
				EXPIRY.getMonthValue(),
				EXPIRY.getYear());
	}

	private PaymentDocument payment(String status) {
		return new PaymentDocument(
				"order-1",
				"transaction-1",
				new BigDecimal("25.00"),
				"USD",
				status,
				"VISA",
				"4242",
				EXPIRY.getMonthValue(),
				EXPIRY.getYear(),
				Instant.now());
	}
}
