package gov.mcit.otp.common;

import static org.assertj.core.api.Assertions.assertThat;

import gov.mcit.otp.common.masking.Masking;
import gov.mcit.otp.support.Verifies;
import org.junit.jupiter.api.Test;

@Verifies({"FR-REQ-013", "FR-OBS-003"})
class MaskingTest {

    @Test
    void afghanPhoneIsMaskedInTheDocumentedShape() {
        assertThat(Masking.maskPhone("+93701234456")).isEqualTo("+93 70* *** 456");
    }

    @Test
    void otherPhoneShapesNeverShowMoreThanLastThreeDigits() {
        assertThat(Masking.maskPhone("+441234567890")).isEqualTo("+*********890");
        assertThat(Masking.maskPhone("123")).isEqualTo("[MASKED]");
        assertThat(Masking.maskPhone(null)).isEmpty();
    }

    @Test
    void emailKeepsFirstCharacterAndDomain() {
        assertThat(Masking.maskEmail("user@example.af")).isEqualTo("u***@example.af");
        assertThat(Masking.maskEmail("not-an-email")).isEqualTo("[MASKED]");
        assertThat(Masking.maskEmail("")).isEmpty();
    }
}