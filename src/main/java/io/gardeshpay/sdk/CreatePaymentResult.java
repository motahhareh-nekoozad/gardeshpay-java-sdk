package io.gardeshpay.sdk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public final class CreatePaymentResult {
    private String paymentId;
    private String authority;
    private String checkoutUrl;
    private String startPayUrl;
    private String redirectUrl;
    private String status;
    private long amountRial;
    private String organizationId;
    private String expiresAt;
    private String customerMobile;
    private String customerFullName;

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public String getAuthority() { return authority; }
    public void setAuthority(String authority) { this.authority = authority; }

    public String getCheckoutUrl() { return checkoutUrl; }
    public void setCheckoutUrl(String checkoutUrl) { this.checkoutUrl = checkoutUrl; }

    /** Prefer this for redirect when present. */
    public String getStartPayUrl() { return startPayUrl; }
    public void setStartPayUrl(String startPayUrl) { this.startPayUrl = startPayUrl; }

    public String getRedirectUrl() { return redirectUrl; }
    public void setRedirectUrl(String redirectUrl) { this.redirectUrl = redirectUrl; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getAmountRial() { return amountRial; }
    public void setAmountRial(long amountRial) { this.amountRial = amountRial; }

    public String getOrganizationId() { return organizationId; }
    public void setOrganizationId(String organizationId) { this.organizationId = organizationId; }

    public String getExpiresAt() { return expiresAt; }
    public void setExpiresAt(String expiresAt) { this.expiresAt = expiresAt; }

    public String getCustomerMobile() { return customerMobile; }
    public void setCustomerMobile(String customerMobile) { this.customerMobile = customerMobile; }

    public String getCustomerFullName() { return customerFullName; }
    public void setCustomerFullName(String customerFullName) { this.customerFullName = customerFullName; }
}
