# Payment service

Mock payment API for Thread & Form learning and local testing.

## Current scope

`POST /api/payments` accepts `{ "orderId": "...", "amount": 68, "currency": "USD" }`
and creates an idempotent `MOCK_APPROVED` result. `GET /api/payments/{orderId}`
reads the result. This service does not collect card details or make real
charges. Use a provider's hosted or tokenized checkout before handling
production payments.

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
