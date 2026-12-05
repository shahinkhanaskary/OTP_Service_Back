package gov.mcit.otp.config;

import java.util.Locale;

/**
 * Runtime roles of the single deployable artifact (TDD, FR-AUT-008).
 * The "migrate" role arrives with Flyway in M1; P0 only needs the three runtime roles.
 */
public enum OtpRole {
    API,
    WORKER,
    ADMIN;

    /** Lower-case name used in logs and metric tags. */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
