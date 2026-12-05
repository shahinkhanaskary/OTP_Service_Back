package gov.mcit.otp.adapter.in.web;

import gov.mcit.otp.common.error.ApiException;
import gov.mcit.otp.common.error.ErrorCode;
import gov.mcit.otp.common.error.ErrorEnvelope;
import gov.mcit.otp.observability.CorrelationIds;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Every failure leaves the service in the SRS 9.3 envelope with the correlation id (FR-OBS-001).
 * Spring's own MVC exceptions (404, 405, 415, malformed body...) are routed through handleExceptionInternal.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Object> handleApi(ApiException ex, WebRequest request) {
        return respond(ex.code().httpStatus(), ex.code(), ex.getMessage(), ex.details(), new HttpHeaders(), request);
    }

    /** Anything unexpected: generic message only, details stay in the log (FR-OBS-003). */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpected(Exception ex, WebRequest request) {
        LOG.error("unhandled exception", ex);
        return respond(500, ErrorCode.INTERNAL_ERROR, ErrorCode.INTERNAL_ERROR.defaultMessage(), Map.of(), new HttpHeaders(), request);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        ErrorCode code = ErrorCode.forFrameworkStatus(statusCode.value());
        return respond(statusCode.value(), code, code.defaultMessage(), Map.of(), headers, request);
    }

    private static ResponseEntity<Object> respond(int status, ErrorCode code, String message, Map<String, Object> details,
                                                  HttpHeaders headers, WebRequest request) {
        Object attr = request.getAttribute(CorrelationIds.ATTRIBUTE, RequestAttributes.SCOPE_REQUEST);
        String correlationId = attr instanceof String s ? s : CorrelationIds.generate();
        HttpHeaders out = new HttpHeaders();
        out.putAll(headers);
        out.setContentType(MediaType.APPLICATION_JSON);
        Object body = ErrorEnvelope.of(code, message, details, correlationId);
        return ResponseEntity.status(status).headers(out).body(body);
    }
}
