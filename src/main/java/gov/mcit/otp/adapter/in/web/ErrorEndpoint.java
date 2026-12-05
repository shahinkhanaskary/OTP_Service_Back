package gov.mcit.otp.adapter.in.web;

import gov.mcit.otp.common.error.ErrorCode;
import gov.mcit.otp.common.error.ErrorEnvelope;
import gov.mcit.otp.observability.CorrelationIds;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Container-level errors (for example an invalid URL rejected before MVC) are forwarded to /error by the servlet container.
 * This replaces Boot's default error page so those responses also use the envelope.
 */
@Controller
public class ErrorEndpoint implements ErrorController {

    @RequestMapping("/error")
    public ResponseEntity<Map<String, Object>> error(HttpServletRequest request) {
        Object attr = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int status = attr instanceof Integer i ? i : 404;   // a direct call to /error is just an unknown resource
        ErrorCode code = ErrorCode.forFrameworkStatus(status);
        String correlationId = CorrelationIds.current(request);
        return ResponseEntity.status(status)
                .header(CorrelationIds.HEADER, correlationId)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ErrorEnvelope.of(code, correlationId));
    }
}
