package gov.mcit.otp.observability;

import static org.assertj.core.api.Assertions.assertThat;

import gov.mcit.otp.support.Verifies;
import org.junit.jupiter.api.Test;

@Verifies("FR-OBS-001")
class CorrelationIdsTest {

    @Test
    void generatedIdsAreValidAndUnique() {
        String a = CorrelationIds.generate();
        String b = CorrelationIds.generate();
        assertThat(a).matches("c-\\d{8}-[0-9a-f]{12}").isNotEqualTo(b);
        assertThat(CorrelationIds.isValid(a)).isTrue();
    }

    @Test
    void unsafeInboundValuesAreRejected() {
        assertThat(CorrelationIds.isValid("short")).isFalse();
        assertThat(CorrelationIds.isValid("has space in it")).isFalse();
        assertThat(CorrelationIds.isValid("line\nbreak-injection")).isFalse();
        assertThat(CorrelationIds.isValid(null)).isFalse();
        assertThat(CorrelationIds.isValid("client-supplied-12345")).isTrue();
    }
}
