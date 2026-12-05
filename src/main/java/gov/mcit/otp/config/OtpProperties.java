package gov.mcit.otp.config;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Layer-2 environment configuration (NFR-DEP-002). OTP_ROLE is mandatory: a missing or unknown value
 * stops the process at startup instead of silently running with the wrong role.
 */
@Validated
@ConfigurationProperties(prefix = "otp")
public record OtpProperties(@NotNull OtpRole role) {
}
