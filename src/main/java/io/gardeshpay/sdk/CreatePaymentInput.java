package io.gardeshpay.sdk;

public final class CreatePaymentInput {
    private String orderRef;
    private long amountRial;
    private String returnUrl;
    private String callbackUrl;
    private String description;
    private Integer expiresInSec;
    private String gatewayId;
    private String customerMobile;
    private String customerFullName;
    private String idempotencyKey;
    private String correlationId;

    public String getOrderRef() { return orderRef; }
    public CreatePaymentInput orderRef(String orderRef) { this.orderRef = orderRef; return this; }

    /** Integer amount in Iranian Rials. */
    public long getAmountRial() { return amountRial; }
    public CreatePaymentInput amountRial(long amountRial) { this.amountRial = amountRial; return this; }

    /** Buyer return URL after bank/checkout. Not proof of payment. */
    public String getReturnUrl() { return returnUrl; }
    public CreatePaymentInput returnUrl(String returnUrl) { this.returnUrl = returnUrl; return this; }

    public String getCallbackUrl() { return callbackUrl; }
    public CreatePaymentInput callbackUrl(String callbackUrl) { this.callbackUrl = callbackUrl; return this; }

    public String getDescription() { return description; }
    public CreatePaymentInput description(String description) { this.description = description; return this; }

    public Integer getExpiresInSec() { return expiresInSec; }
    public CreatePaymentInput expiresInSec(Integer expiresInSec) { this.expiresInSec = expiresInSec; return this; }

    public String getGatewayId() { return gatewayId; }
    public CreatePaymentInput gatewayId(String gatewayId) { this.gatewayId = gatewayId; return this; }

    public String getCustomerMobile() { return customerMobile; }
    public CreatePaymentInput customerMobile(String customerMobile) { this.customerMobile = customerMobile; return this; }

    public String getCustomerFullName() { return customerFullName; }
    public CreatePaymentInput customerFullName(String customerFullName) { this.customerFullName = customerFullName; return this; }

    public String getIdempotencyKey() { return idempotencyKey; }
    public CreatePaymentInput idempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; return this; }

    public String getCorrelationId() { return correlationId; }
    public CreatePaymentInput correlationId(String correlationId) { this.correlationId = correlationId; return this; }
}
