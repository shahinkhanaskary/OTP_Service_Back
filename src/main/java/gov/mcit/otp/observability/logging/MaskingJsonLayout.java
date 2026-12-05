package gov.mcit.otp.observability.logging;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.IThrowableProxy;
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import ch.qos.logback.core.LayoutBase;
import gov.mcit.otp.common.masking.LogRedactor;
import java.util.List;
import java.util.Map;
import org.slf4j.event.KeyValuePair;

/**
 * One JSON object per line (FR-OBS-002) with every text value passed through {@link LogRedactor} (FR-OBS-003).
 * Fields: timestamp (UTC), level, logger, thread, role, message, the whitelisted MDC fields, key-value pairs
 * given through the SLF4J fluent API, exception and stack_trace. Non-whitelisted MDC keys are dropped.
 */
public class MaskingJsonLayout extends LayoutBase<ILoggingEvent> {

    /** MDC keys allowed in a log line (FR-OBS-002). */
    static final List<String> MDC_FIELDS = List.of(
            "correlation_id", "client_id", "otp_id", "event", "result", "provider", "latency_ms", "recipient_masked");

    private String role = "unset";

    /** Set from logback-spring.xml (env OTP_ROLE). */
    public void setRole(String role) {
        this.role = role == null || role.isBlank() ? "unset" : role;
    }

    @Override
    public String doLayout(ILoggingEvent event) {
        StringBuilder sb = new StringBuilder(256).append('{');
        field(sb, "timestamp", event.getInstant().toString(), true);
        field(sb, "level", event.getLevel().toString(), false);
        field(sb, "logger", event.getLoggerName(), false);
        field(sb, "thread", event.getThreadName(), false);
        field(sb, "role", role, false);
        field(sb, "message", LogRedactor.redact(event.getFormattedMessage()), false);

        Map<String, String> mdc = event.getMDCPropertyMap();
        if (mdc != null) {
            for (String key : MDC_FIELDS) {
                String value = mdc.get(key);
                if (value != null) {
                    field(sb, key, LogRedactor.redact(value), false);
                }
            }
        }
        List<KeyValuePair> pairs = event.getKeyValuePairs();
        if (pairs != null) {
            for (KeyValuePair pair : pairs) {
                if (pair.key != null && pair.value != null && !MDC_FIELDS.contains(pair.key)) {
                    field(sb, "kv." + pair.key, LogRedactor.redact(String.valueOf(pair.value)), false);
                }
            }
        }
        IThrowableProxy throwable = event.getThrowableProxy();
        if (throwable != null) {
            field(sb, "exception", LogRedactor.redact(throwable.getClassName() + ": " + throwable.getMessage()), false);
            field(sb, "stack_trace", LogRedactor.redact(ThrowableProxyUtil.asString(throwable)), false);
        }
        return sb.append("}\n").toString();
    }

    private static void field(StringBuilder sb, String name, String value, boolean first) {
        if (!first) {
            sb.append(',');
        }
        sb.append('"').append(escape(name)).append("\":\"").append(escape(value)).append('"');
    }

    static String escape(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(value.length() + 8);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20 || c == '\u2028' || c == '\u2029') {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        return out.toString();
    }
}
