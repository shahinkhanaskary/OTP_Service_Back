package gov.mcit.otp.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import gov.mcit.otp.support.AbstractIntegrationTest;
import gov.mcit.otp.support.Http;
import gov.mcit.otp.support.Verifies;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;

@Verifies("FR-OBS-001")
class CorrelationIdIT extends AbstractIntegrationTest {

    @Test
    void notFoundUsesTheEnvelopeAndHeaderEqualsBodyCorrelationId() {
        HttpResponse<String> response = Http.get(apiUrl("/v1/does-not-exist"));

        assertThat(response.statusCode()).isEqualTo(404);
        String header = response.headers().firstValue("X-Correlation-Id").orElseThrow();
        assertThat(Http.jsonString(response.body(), "correlation_id")).isEqualTo(header);
        assertThat(Http.jsonString(response.body(), "code")).isEqualTo("NOT_FOUND");
        assertThat(response.headers().firstValue("Content-Type").orElse("")).startsWith("application/json");
        assertThat(response.body()).doesNotContain("Exception").doesNotContain("at gov.mcit");
    }

    @Test
    void validInboundCorrelationIdIsKept() {
        HttpResponse<String> response = Http.get(apiUrl("/v1/nothing"), "X-Correlation-Id", "client-supplied-12345");

        assertThat(response.headers().firstValue("X-Correlation-Id")).contains("client-supplied-12345");
        assertThat(Http.jsonString(response.body(), "correlation_id")).isEqualTo("client-supplied-12345");
    }

    @Test
    void unsafeInboundCorrelationIdIsReplaced() {
        HttpResponse<String> response = Http.get(apiUrl("/v1/nothing"), "X-Correlation-Id", "x y");

        String header = response.headers().firstValue("X-Correlation-Id").orElseThrow();
        assertThat(header).matches("c-\\d{8}-[0-9a-f]{12}");
        assertThat(Http.jsonString(response.body(), "correlation_id")).isEqualTo(header);
    }

    @Test
    void directCallToTheErrorPathIsAnEnvelopedNotFound() {
        HttpResponse<String> response = Http.get(apiUrl("/error"));

        assertThat(response.statusCode()).isEqualTo(404);
        assertThat(Http.jsonString(response.body(), "code")).isEqualTo("NOT_FOUND");
        assertThat(Http.jsonString(response.body(), "correlation_id"))
                .isEqualTo(response.headers().firstValue("X-Correlation-Id").orElseThrow());
    }
}
