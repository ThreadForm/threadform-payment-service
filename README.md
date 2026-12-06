# Payment service

Mock payment API for Thread & Form learning and local testing.

## Current scope

`POST /api/payments` accepts an order ID, amount, currency, a `mockOutcome`
(`APPROVE` or `DECLINE`), and masked card metadata: brand, last four digits,
and expiry month/year. It records a `MOCK_APPROVED` or `MOCK_DECLINED` result.
An approved result is idempotent; a declined payment can be retried and updated
to approved. The full card number, cardholder name, and CVV are never sent to or
stored by this service. `GET /api/payments/{orderId}` reads the result.

These service routes are for internal checkout use and are not exposed directly
through the API Gateway. Customers submit the payment form through the
owner-checked order payment route and see status in their order history.

After creating a pending order, the portal shows a mock card form and lets you
select an approved or declined simulation. A decline leaves the order awaiting
payment and releases reserved inventory so the customer can retry. This
service does not collect full card details or make real charges. Use a
provider's hosted or tokenized checkout before handling production payments.

Example internal request:

```json
{
  "orderId": "order-uuid",
  "amount": 68,
  "currency": "USD",
  "mockOutcome": "APPROVE",
  "cardBrand": "VISA",
  "lastFour": "4242",
  "expiryMonth": 12,
  "expiryYear": 2030
}
```

## Local development

Prerequisites: Java 21 and MongoDB. The default database is
`threadform_payments`; set `MONGODB_URI` to override the connection string.

```powershell
.\mvnw.cmd spring-boot:run
```

The service listens on port `8086`; health is available at
`http://localhost:8086/actuator/health`.

## Checks

```powershell
.\mvnw.cmd test
```
