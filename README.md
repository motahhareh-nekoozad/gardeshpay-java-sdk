# GardeshPay Java SDK (`gardeshpay-sdk`)

Official **Java SDK** for the **GardeshPay Merchant API**.

It wraps the payment APIs merchants call from their backend: create → redirect buyer → verify before fulfill, with **API key + HMAC-SHA256** request signing (and webhook signature helpers).

Structure mirrors the Node SDK (`gardeshpay-sdk`): `Hmac`, types, `GardeshPayException`, `GardeshPay`, `Webhooks`.

```xml
<dependency>
  <groupId>io.gardeshpay</groupId>
  <artifactId>gardeshpay-sdk</artifactId>
  <version>0.1.0</version>
</dependency>
```

Gradle:

```kotlin
implementation("io.gardeshpay:gardeshpay-sdk:0.1.0")
```

> **Server-side only.** Never put `apiKey` / `hmacSecret` in browser or mobile client code.

Requires **Java 11+**.

---

## What this package does

| You call | SDK does |
|----------|----------|
| `createPayment(...)` | `POST /v1/payments` + HMAC headers + idempotency |
| `verifyPayment(id)` | `POST /v1/payments/{id}/verify` (fulfillment gate) |
| `getPayment(id)` | `GET /v1/payments/{id}` |
| `Webhooks.verify(...)` | Check inbound webhook HMAC (notification only) |

Same HTTP API as cURL / OpenAPI / Node SDK — just less boilerplate.

---

## Quick start

```java
import io.gardeshpay.sdk.*;

GardeshPay gp = new GardeshPay(new GardeshPayOptions()
    .apiKey(System.getenv("GARDESHPAY_API_KEY"))
    .hmacSecret(System.getenv("GARDESHPAY_HMAC_SECRET"))
    .baseUrl(System.getenv("GARDESHPAY_BASE_URL")) // e.g. https://api.example.com/v1
);

// 1) Create payment
CreatePaymentResult payment = gp.createPayment(new CreatePaymentInput()
    .orderRef("ORD-1001")
    .amountRial(250_000)
    .returnUrl("https://shop.example.com/return")
    .description("Order 1001")
    .customerMobile("09121234567")
    .customerFullName("Mina Karimi")
);

// 2) Redirect the buyer
String redirectTo = payment.getStartPayUrl() != null
    ? payment.getStartPayUrl()
    : payment.getCheckoutUrl();

// 3) On returnUrl — ALWAYS verify before fulfill
VerifyPaymentResult verified = gp.verifyPayment(payment.getPaymentId());
if (PaymentStatus.SUCCEEDED.equals(verified.getStatus())) {
    // ship / unlock order
}
```

---

## Auth (HMAC)

Every request is signed as:

```text
METHOD\nPATH?QUERY\nTIMESTAMP\nNONCE\nSHA256_HEX(body)
X-Signature = Base64(HMAC-SHA256(hmacSecret, canonical))
```

Headers sent automatically:

- `X-Api-Key`
- `X-Timestamp` (unix seconds)
- `X-Nonce`
- `X-Signature`
- `Idempotency-Key` on create / verify

Get keys from the merchant portal after your gateway is **ACTIVE** (API keys page).

---

## Webhooks (optional notifications)

Webhooks are **not** proof of payment. Always `verifyPayment` (or GET status) before fulfill.

```java
import io.gardeshpay.sdk.Webhooks;

Webhooks.VerifyResult result = Webhooks.verify(
    System.getenv("GARDESHPAY_WEBHOOK_SECRET"),
    rawBody,
    headers
);
if (!result.isOk()) {
    // 401 — result.getReason()
    return;
}
// enqueue background verifyPayment(paymentId) — then fulfill
```

Configure the webhook URL + secret on the gateway settings page in the portal.

---

## API reference

### `new GardeshPay(options)`

| Option | Required | Description |
|--------|----------|-------------|
| `apiKey` | yes | Portal API key (`pk_…`) |
| `hmacSecret` | yes | HMAC secret for that key |
| `baseUrl` | yes | Base URL **including** `/v1` |
| `timeoutMs` | no | Default `30000` |
| `httpClient` | no | Custom `HttpClient` (tests) |

### `createPayment(input)`

| Field | Required | Notes |
|-------|----------|-------|
| `orderRef` | yes | Your order id |
| `amountRial` | yes | Integer Rials |
| `returnUrl` | yes | Buyer browser return (not proof) |
| `callbackUrl` | no | Optional webhook override if allowed |
| `description` | no | max 256 |
| `expiresInSec` | no | 60–86400 |
| `gatewayId` | no | UUID when API key is not gateway-bound |
| `customerMobile` | no (recommended) | `09…` or `+98…` |
| `customerFullName` | no | max 128 |
| `idempotencyKey` | no | Auto UUID if omitted |

### `verifyPayment(paymentId)`

Fulfill only when `status.equals("SUCCEEDED")`. Safe to retry (idempotent).

### Errors

Failed HTTP calls throw `GardeshPayException` with `status`, optional `code` / `correlationId`, and problem-details when present.

---

## Development

```bash
mvn test
mvn package
```

---

## Security checklist

- [ ] Store secrets in env / secret manager — never in git or frontend
- [ ] Use HTTPS `returnUrl` / webhook URL
- [ ] Treat `returnUrl` query as a hint only
- [ ] Treat webhook as a hint only
- [ ] Fulfill only after `verifyPayment` → `SUCCEEDED`
- [ ] Use unique `orderRef` / idempotency keys

---

## License

MIT © GardeshPay
