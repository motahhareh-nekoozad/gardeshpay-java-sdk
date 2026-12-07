package io.gardeshpay.sdk;

/** Known Merchant API payment statuses. */
public final class PaymentStatus {
    public static final String CREATED = "CREATED";
    public static final String AWAITING_PAYMENT = "AWAITING_PAYMENT";
    public static final String SUCCEEDED = "SUCCEEDED";
    public static final String FAILED = "FAILED";
    public static final String EXPIRED = "EXPIRED";
    public static final String REVIEW = "REVIEW";
    public static final String CANCELLED = "CANCELLED";

    private PaymentStatus() {}
}
