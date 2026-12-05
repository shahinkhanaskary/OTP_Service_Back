package gov.mcit.otp.observability;

import jakarta.servlet.http.HttpServletRequest;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;
import org.slf4j.MDC;

/** Correlation id conventions (FR-OBS-001): header, request attribute, MDC key and id format "c-yyyyMMdd-xxxxxxxxxxxx". */
public final class CorrelationIds {

    public static final String HEADER = "X-Correlation-Id";
    public static final String ATTRIBUTE = "gov.mcit.otp.correlationId";
    public static final String MDC_KEY = "correlation_id";

    /** Inbound ids are accepted only in this safe shape (no log injection); anything else is replaced. */
    private static final Pattern VALID = Pattern.compile("^[A-Za-z0-9._-]{8,64}$");
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private CorrelationIds() {
    }

    public static boolean isValid(String candidate) {
        return candidate != null && VALID.matcher(candidate).matches();
    }

    public static String generate() {
        StringBuilder sb = new StringBuilder("c-")
                .append(LocalDate.now(ZoneOffset.UTC).format(DateTimeFormatter.BASIC_ISO_DATE))
                .append('-');
        for (int i = 0; i < 12; i++) {
            sb.append(HEX[RANDOM.nextInt(HEX.length)]);
        }
        return sb.toString();
    }

    /** Id of the current request; never null. Falls back to MDC, then to a fresh id. */
    public static String current(HttpServletRequest request) {
        Object attr = request == null ? null : request.getAttribute(ATTRIBUTE);
        if (attr instanceof String s && !s.isEmpty()) {
            return s;
        }
        String fromMdc = MDC.get(MDC_KEY);
        return fromMdc != null ? fromMdc : generate();
    }
}
