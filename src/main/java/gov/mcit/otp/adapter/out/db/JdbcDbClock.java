package gov.mcit.otp.adapter.out.db;

import gov.mcit.otp.common.time.DbClock;
import java.time.Instant;
import java.time.OffsetDateTime;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** PostgreSQL clock_timestamp(): real time at call, not the transaction start. */
@Component
public class JdbcDbClock implements DbClock {

    private final JdbcTemplate jdbc;

    public JdbcDbClock(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Instant now() {
        OffsetDateTime value = jdbc.queryForObject("select clock_timestamp()", OffsetDateTime.class);
        if (value == null) {
            throw new IllegalStateException("database returned no clock value");
        }
        return value.toInstant();
    }
}
