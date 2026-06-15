package com.groqchat.exception;

/**
 * Thrown when the Groq API returns a non-2xx HTTP response.
 */
public class GroqApiException extends RuntimeException {

    private final int httpStatus;
    private final String responseBody;

    public GroqApiException(int httpStatus, String responseBody) {
        super(String.format("Groq API error [HTTP %d]: %s", httpStatus, responseBody));
        this.httpStatus   = httpStatus;
        this.responseBody = responseBody;
    }

    public GroqApiException(String message, Throwable cause) {
        super(message, cause);
        this.httpStatus   = -1;
        this.responseBody = "";
    }

    public int    getHttpStatus()    { return httpStatus; }
    public String getResponseBody()  { return responseBody; }

    /** True when the error is likely transient (rate-limit / server error). */
    public boolean isRetryable() {
        return httpStatus == 429 || httpStatus >= 500;
    }
}
