package gov.mcit.otp.common.error;

/**
 * Error catalogue of SRS 9.3 plus NOT_FOUND, METHOD_NOT_ALLOWED and INTERNAL_ERROR (Decision D-P7, approved).
 * Pure Java: no Spring or HTTP library types (TDD hexagonal rule).
 */
public enum ErrorCode {
    VALIDATION_ERROR(400),
    INVALID_CODE(400),
    UNAUTHORIZED(401),
    FORBIDDEN(403),
    CLIENT_DISABLED(403),
    DESTINATION_BLOCKED(403),
    NOT_FOUND(404),                 // D-P7
    OTP_NOT_FOUND(404),
    METHOD_NOT_ALLOWED(405),        // D-P7
    OTP_ALREADY_USED(409),
    INVALID_STATE(409),
    IDEMPOTENCY_KEY_REUSED(409),
    OTP_EXPIRED(410),
    PAYLOAD_TOO_LARGE(413),
    UNSUPPORTED_MEDIA_TYPE(415),
    DESTINATION_NOT_SUPPORTED(422),
    SENDER_NOT_APPROVED(422),
    OTP_LOCKED(423),
    RATE_LIMITED(429),
    RESEND_COOLDOWN(429),
    RESEND_LIMIT_REACHED(429),
    QUOTA_EXCEEDED(429),
    INTERNAL_ERROR(500),            // D-P7
    SERVICE_UNAVAILABLE(503);

    private final int httpStatus;

    ErrorCode(int httpStatus) {
        this.httpStatus = httpStatus;
    }

    public int httpStatus() {
        return httpStatus;
    }

    /**
     * Code for a framework-level HTTP status (unknown path, wrong method, bad payload, container error).
     * Statuses outside the catalogue: other 4xx fall back to VALIDATION_ERROR, 5xx to INTERNAL_ERROR.
     */
    public static ErrorCode forFrameworkStatus(int status) {
        return switch (status) {
            case 400 -> VALIDATION_ERROR;
            case 401 -> UNAUTHORIZED;
            case 403 -> FORBIDDEN;
            case 404 -> NOT_FOUND;
            case 405 -> METHOD_NOT_ALLOWED;
            case 413 -> PAYLOAD_TOO_LARGE;
            case 415 -> UNSUPPORTED_MEDIA_TYPE;
            case 503 -> SERVICE_UNAVAILABLE;
            default -> status >= 500 ? INTERNAL_ERROR : VALIDATION_ERROR;
        };
    }

    /** Fixed, non-revealing default message (no internals, FR-OBS-003). */
    public String defaultMessage() {
        return switch (this) {
            case VALIDATION_ERROR -> "The request is not valid.";
            case NOT_FOUND -> "The requested resource was not found.";
            case METHOD_NOT_ALLOWED -> "The HTTP method is not allowed for this resource.";
            case UNSUPPORTED_MEDIA_TYPE -> "The content type is not supported.";
            case PAYLOAD_TOO_LARGE -> "The request body is too large.";
            case UNAUTHORIZED -> "Authentication is required.";
            case FORBIDDEN -> "The caller is not allowed to perform this operation.";
            case SERVICE_UNAVAILABLE -> "The service is temporarily unavailable.";
            case INTERNAL_ERROR -> "An unexpected error occurred.";
            default -> "The request could not be completed.";
        };
    }
}
