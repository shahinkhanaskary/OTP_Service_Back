package gov.mcit.otp.common.error;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Builds the error body: {"error": {"code", "message", ...details}, "correlation_id": "..."} (FR-OBS-001, SRS 9.3).
 * Plain maps keep this class free of any JSON library.
 */
public final class ErrorEnvelope {

    private ErrorEnvelope() {
    }

    public static Map<String, Object> of(ErrorCode code, String message, Map<String, Object> details, String correlationId) {
        Map<String, Object> error = new LinkedHashMap<>();
        error.put("code", code.name());
        error.put("message", message);
        error.putAll(details);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", error);
        body.put("correlation_id", correlationId);
        return body;
    }

    public static Map<String, Object> of(ErrorCode code, String correlationId) {
        return of(code, code.defaultMessage(), Map.of(), correlationId);
    }
}
