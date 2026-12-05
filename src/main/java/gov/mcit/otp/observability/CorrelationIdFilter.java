package gov.mcit.otp.observability;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Assigns the correlation id before anything else runs (FR-OBS-001): header set on every response, MDC for logs,
 * request attribute for the error envelope. Also writes one structured completion line per request
 * (event, result, latency_ms) for FR-OBS-002. Query strings are never logged.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    private static final Logger LOG = LoggerFactory.getLogger(CorrelationIdFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String inbound = request.getHeader(CorrelationIds.HEADER);
        String id = CorrelationIds.isValid(inbound) ? inbound : CorrelationIds.generate();
        request.setAttribute(CorrelationIds.ATTRIBUTE, id);
        response.setHeader(CorrelationIds.HEADER, id);
        MDC.put(CorrelationIds.MDC_KEY, id);
        long start = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.put("event", "http.request");
            MDC.put("result", Integer.toString(response.getStatus()));
            MDC.put("latency_ms", Long.toString((System.nanoTime() - start) / 1_000_000));
            LOG.info("{} {}", request.getMethod(), request.getRequestURI());
            MDC.clear();
        }
    }
}
