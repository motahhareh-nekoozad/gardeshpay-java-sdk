package io.gardeshpay.sdk;

/** Thrown when a Merchant API HTTP call fails. */
public final class GardeshPayException extends RuntimeException {
    private final int status;
    private final String code;
    private final String correlationId;
    private final ProblemDetails problem;
    private final String bodyText;

    public GardeshPayException(
            String message,
            int status,
            String code,
            String correlationId,
            ProblemDetails problem,
            String bodyText) {
        super(message);
        this.status = status;
        this.code = code;
        this.correlationId = correlationId;
        this.problem = problem;
        this.bodyText = bodyText;
    }

    public GardeshPayException(String message, int status) {
        this(message, status, null, null, null, null);
    }

    public int getStatus() { return status; }
    public String getCode() { return code; }
    public String getCorrelationId() { return correlationId; }
    public ProblemDetails getProblem() { return problem; }
    public String getBodyText() { return bodyText; }
}
