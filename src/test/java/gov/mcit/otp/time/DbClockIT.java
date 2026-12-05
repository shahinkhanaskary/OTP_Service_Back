package gov.mcit.otp.time;

import static org.assertj.core.api.Assertions.assertThat;

import gov.mcit.otp.common.time.DbClock;
import gov.mcit.otp.support.AbstractIntegrationTest;
import gov.mcit.otp.support.Verifies;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** BR-12 groundwork: the clock port reads PostgreSQL time. */
@Verifies("BR-12")
class DbClockIT extends AbstractIntegrationTest {

    @Autowired
    DbClock dbClock;

    @Test
    void databaseTimeIsCloseToTheTestMachineAndMovesForward() throws InterruptedException {
        Instant first = dbClock.now();
        Thread.sleep(20);
        Instant second = dbClock.now();

        assertThat(Duration.between(first, Instant.now()).abs()).isLessThan(Duration.ofSeconds(5));
        assertThat(second).isAfter(first);
    }
}
