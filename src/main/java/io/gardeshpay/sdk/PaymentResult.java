package io.gardeshpay.sdk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class PaymentResult {
    private String paymentId;
    private String authority;
    private String status;
    private long amountRial;
    private String orderRef;
    private String checkoutUrl;
    private String startPayUrl;
    private String expiresAt;
    private String verifiedAt;
    private String reviewReason;
    private String fraudCode;
    private String customerMobile;
    private String customerFullName;

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getAuthority() { return authority; }
    public void setAuthority(String authority) { this.authority = authority; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getAmountRial() { return amountRial; }
    public void setAmountRial(long amountRial) { this.amountRial = amountRial; }

    public String getOrderRef() { return orderRef; }
    public void setOrderRef(String orderRef) { this.orderRef = orderRef; }

    public String getCheckoutUrl() { return checkoutUrl; }
    public void setCheckoutUrl(String checkoutUrl) { this.checkoutUrl = checkoutUrl; }

    public String getStartPayUrl() { return startPayUrl; }
    public void setStartPayUrl(String startPayUrl) { this.startPayUrl = startPayUrl; }

    public String getExpiresAt() { return expiresAt; }
    public void setExpiresAt(String expiresAt) { this.expiresAt = expiresAt; }

    public String getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(String verifiedAt) { this.verifiedAt = verifiedAt; }

    public String getReviewReason() { return reviewReason; }
    public void setReviewReason(String reviewReason) { this.reviewReason = reviewReason; }

    public String getFraudCode() { return fraudCode; }
    public void setFraudCode(String fraudCode) { this.fraudCode = fraudCode; }

    public String getCustomerMobile() { return customerMobile; }
    public void setCustomerMobile(String customerMobile) { this.customerMobile = customerMobile; }

    public String getCustomerFullName() { return customerFullName; }
    public void setCustomerFullName(String customerFullName) { this.customerFullName = customerFullName; }
}
