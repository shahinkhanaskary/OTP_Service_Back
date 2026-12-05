package gov.mcit.otp.common;

import static org.assertj.core.api.Assertions.assertThat;

import gov.mcit.otp.common.error.ErrorCode;
import gov.mcit.otp.common.error.ErrorEnvelope;
import gov.mcit.otp.support.Verifies;
import java.util.Map;
import org.junit.jupiter.api.Test;

@Verifies("FR-OBS-001")
class ErrorCodeTest {

    @Test
    void catalogueStatusesFollowSrs93AndD_P7() {
        assertThat(ErrorCode.OTP_NOT_FOUND.httpStatus()).isEqualTo(404);
        assertThat(ErrorCode.NOT_FOUND.httpStatus()).isEqualTo(404);
        assertThat(ErrorCode.METHOD_NOT_ALLOWED.httpStatus()).isEqualTo(405);
        assertThat(ErrorCode.INTERNAL_ERROR.httpStatus()).isEqualTo(500);
        assertThat(ErrorCode.OTP_EXPIRED.httpStatus()).isEqualTo(410);
        assertThat(ErrorCode.OTP_LOCKED.httpStatus()).isEqualTo(423);
        assertThat(ErrorCode.RESEND_COOLDOWN.httpStatus()).isEqualTo(429);
        assertThat(ErrorCode.values()).hasSize(24);
    }

    @Test
    void frameworkStatusesMapToACode() {
        assertThat(ErrorCode.forFrameworkStatus(404)).isEqualTo(ErrorCode.NOT_FOUND);
        assertThat(ErrorCode.forFrameworkStatus(405)).isEqualTo(ErrorCode.METHOD_NOT_ALLOWED);
        assertThat(ErrorCode.forFrameworkStatus(415)).isEqualTo(ErrorCode.UNSUPPORTED_MEDIA_TYPE);
        assertThat(ErrorCode.forFrameworkStatus(502)).isEqualTo(ErrorCode.INTERNAL_ERROR);
        assertThat(ErrorCode.forFrameworkStatus(406)).isEqualTo(ErrorCode.VALIDATION_ERROR);
    }

    @Test
    void envelopeCarriesCodeMessageDetailsAndCorrelationId() {
        Map<String, Object> body = ErrorEnvelope.of(ErrorCode.RESEND_COOLDOWN, "Wait.", Map.of("retry_after_seconds", 30), "c-1");
        assertThat(body).containsEntry("correlation_id", "c-1");
        assertThat(body.get("error")).isEqualTo(Map.of("code", "RESEND_COOLDOWN", "message", "Wait.", "retry_after_seconds", 30));
    }
}
