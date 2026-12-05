package gov.mcit.otp.common;

import static org.assertj.core.api.Assertions.assertThat;

import gov.mcit.otp.common.masking.LogRedactor;
import gov.mcit.otp.support.Verifies;
import org.junit.jupiter.api.Test;

@Verifies("FR-OBS-003")
class LogRedactorTest {

    @Test
    void keyValueCodeIsRedactedInPlainAndJsonForms() {
        assertThat(LogRedactor.redact("verify failed code=482915")).doesNotContain("482915");
        assertThat(LogRedactor.redact("{\"code\":\"482915\",\"x\":1}")).doesNotContain("482915");
    }

    @Test
    void phoneNumbersAreMaskedInAllCommonShapes() {
        for (String raw : new String[] {"+93701234456", "+93 70 123 4456", "93701234456", "0701234456", "701234456"}) {
            String out = LogRedactor.redact("to " + raw + " now");
            assertThat(out).contains("+93 70* *** 456");
            assertThat(out).doesNotContain("1234456");
        }
    }

    @Test
    void bearerTokensJwtsAndHashesAreRemoved() {
        assertThat(LogRedactor.redact("Authorization: Bearer abc.def-123")).doesNotContain("abc.def-123");
        assertThat(LogRedactor.redact("t eyJhbGciOi.eyJzdWIiOiIx.sig_abc")).doesNotContain("eyJ");
        assertThat(LogRedactor.redact("h " + "a".repeat(64))).doesNotContain("aaaaaaaa");
    }

    @Test
    void emailIsMasked() {
        assertThat(LogRedactor.redact("mail user@example.af")).contains("u***@example.af").doesNotContain("user@");
    }

    @Test
    void ordinaryIdentifiersAndNumbersSurvive() {
        String line = "otp_id=3f2a9c1e-77aa-4c7a-8e21-91d0f4a7b3c5 latency_ms=12 ts=1730900000123 correlation_id=c-20261106-8841";
        assertThat(LogRedactor.redact(line)).isEqualTo(line);
    }
}
