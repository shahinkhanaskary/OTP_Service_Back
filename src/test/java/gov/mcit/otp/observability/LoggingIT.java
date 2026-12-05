package gov.mcit.otp.observability;

import static org.assertj.core.api.Assertions.assertThat;

import gov.mcit.otp.support.AbstractIntegrationTest;
import gov.mcit.otp.support.Http;
import gov.mcit.otp.support.Verifies;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.test.context.TestPropertySource;

/** Exit criterion 5: JSON fields present on a real request, planted secrets never reach stdout, also at DEBUG level. */
@Verifies({"FR-OBS-002", "FR-OBS-003"})
@ExtendWith(OutputCaptureExtension.class)
@TestPropertySource(properties = "logging.level.gov.mcit.otp=DEBUG")
class LoggingIT extends AbstractIntegrationTest {

    private static final Logger LOG = LoggerFactory.getLogger("gov.mcit.otp.test.planted");

    @Test
    void requestLineIsJsonWithCorrelationEventResultAndLatency(CapturedOutput output) {
        String id = "log-check-123456";
        Http.get(apiUrl("/v1/log-check"), "X-Correlation-Id", id);

        String line = output.getAll().lines()
                .filter(l -> l.contains("\"event\":\"http.request\"") && l.contains(id))
                .findFirst().orElseThrow();
        assertThat(line).startsWith("{").endsWith("}");
        for (String field : new String[] {"timestamp", "level", "logger", "message", "correlation_id", "event", "result", "latency_ms"}) {
            assertThat(line).contains("\"" + field + "\":\"");
        }
        assertThat(line).contains("\"result\":\"404\"").doesNotContain("?");
    }

    @Test
    void plantedCodePhoneAndTokenNeverAppearInOutput(CapturedOutput output) {
        LOG.debug("debug planted code=482915 phone=+93701234456 Authorization: Bearer eyJhbGciOi.eyJzdWIiOiIx.sig_abc");
        LOG.info("info planted {\"code\":\"482915\"} 0701234456");
        LOG.error("error planted", new IllegalStateException("token=s3cr3t-value code=482915"));
        Http.get(apiUrl("/v1/planted?code=482915&phone=%2B93701234456"));

        String all = output.getAll();
        assertThat(all).contains("planted");
        assertThat(all).doesNotContain("482915").doesNotContain("1234456")
                .doesNotContain("eyJhbGci").doesNotContain("s3cr3t-value");
    }
}
