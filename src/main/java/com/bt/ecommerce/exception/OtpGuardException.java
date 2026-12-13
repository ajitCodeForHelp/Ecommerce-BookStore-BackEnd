package com.bt.ecommerce.exception;

/**
 * Thrown when an OTP request is refused by the abuse protection layer (captcha / rate limit).
 * errorCode 2 = captcha missing/wrong (client must fetch a new captcha),
 * errorCode 3 = rate limited (client must wait {@link #getRetryAfterSeconds()} seconds).
 */
public class OtpGuardException extends BadRequestException {

    public static final int CAPTCHA_FAILED = 2;
    public static final int RATE_LIMITED = 3;

    private final int errorCode;
    private final long retryAfterSeconds;

    public OtpGuardException(int errorCode, String message, long retryAfterSeconds) {
        super(message);
        this.errorCode = errorCode;
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public int getErrorCode() {
        return errorCode;
    }

    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }
}
