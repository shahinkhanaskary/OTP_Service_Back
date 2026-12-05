package gov.mcit.otp.observability;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.LoggingEvent;
import gov.mcit.otp.observability.logging.MaskingJsonLayout;
import gov.mcit.otp.support.Verifies;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

@Verifies({"FR-OBS-002", "FR-OBS-003"})
class MaskingJsonLayoutTest {

    private final MaskingJsonLayout layout = new MaskingJsonLayout();

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    private String render(String message, Throwable error) {
        Logger logger = (Logger) LoggerFactory.getLogger("gov.mcit.otp.test");
        return layout.doLayout(new LoggingEvent(Logger.FQCN, logger, Level.INFO, message, error, null));
    }

    @Test
    void lineIsOneJsonObjectWithTheRequiredFields() {
        layout.setRole("api");
        MDC.put("correlation_id", "c-20261106-abcdef123456");
        MDC.put("event", "otp.verify");
        MDC.put("result", "VERIFIED");
        MDC.put("latency_ms", "12");
        MDC.put("not_whitelisted", "must-not-appear");
        String line = render("hello", null);

        assertThat(line).startsWith("{").endsWith("}\n");
        assertThat(line.indexOf('\n')).isEqualTo(line.length() - 1);
        for (String field : new String[] {"timestamp", "level", "logger", "thread", "role", "message", "correlation_id", "event", "result", "latency_ms"}) {
            assertThat(line).contains("\"" + field + "\":\"");
        }
        assertThat(line).contains("\"role\":\"api\"").contains("\"level\":\"INFO\"").contains("\"message\":\"hello\"");
        assertThat(line).doesNotContain("must-not-appear");
    }

    @Test
    void plantedCodePhoneAndTokenNeverReachTheLine() {
        String line = render("code=482915 to +93701234456 Authorization: Bearer abc.def-123 user@example.af", null);
        assertThat(line).doesNotContain("482915").doesNotContain("1234456").doesNotContain("abc.def-123").doesNotContain("user@");
        assertThat(line).contains("+93 70* *** 456");
    }

    @Test
    void exceptionTextIsRedactedToo() {
        String line = render("failed", new IllegalStateException("bad code=482915"));
        assertThat(line).contains("\"exception\":\"java.lang.IllegalStateException").doesNotContain("482915");
    }

    @Test
    void quotesAndControlCharactersAreEscaped() {
        String line = render("a \"quoted\"\nnew line", null);
        assertThat(line).contains("a \\\"quoted\\\"\\nnew line");
        assertThat(line.indexOf('\n')).isEqualTo(line.length() - 1);
    }
}
