package gov.mcit.otp.common.time;

import java.time.Instant;

/**
 * Port for the authoritative time source (BR-12): expiry and cool-down decisions use the database clock,
 * never the application server clock. Implemented by adapter.out.db.JdbcDbClock.
 */
public interface DbClock {

    /** Current database time in UTC. */
    Instant now();
}
