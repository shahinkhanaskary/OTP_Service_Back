package gov.mcit.otp.config;

import static org.assertj.core.api.Assertions.assertThat;

import gov.mcit.otp.OtpServiceApplication;
import gov.mcit.otp.support.Http;
import gov.mcit.otp.support.Verifies;
import java.time.Duration;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Arguments, not builder properties (see RoleStartupIT). Exit criterion 2 (part 2): stopping PostgreSQL makes readiness report not ready, liveness stays UP. Own container, so it cannot disturb other tests. */
@Verifies("FR-OBS-006")
class ReadinessIT {

    @Test
    void readinessGoesDownWhenPostgresStopsAndLivenessStaysUp() {
        try (PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18")) {
            postgres.start();
            try (ConfigurableApplicationContext ctx = new SpringApplicationBuilder(OtpServiceApplication.class)
                    .run(
                            "--otp.role=api",
                            "--server.port=0",
                            "--management.server.port=0",
                            "--spring.datasource.url=" + postgres.getJdbcUrl(),
                            "--spring.datasource.username=" + postgres.getUsername(),
                            "--spring.datasource.password=" + postgres.getPassword(),
                            "--spring.datasource.hikari.connection-timeout=1000",
                            "--spring.datasource.hikari.validation-timeout=1000")) {
                String management = "http://localhost:" + ctx.getEnvironment().getProperty("local.management.port");
                assertThat(Http.get(management + "/actuator/health/readiness").statusCode()).isEqualTo(200);

                postgres.stop();

                Awaitility.await().atMost(Duration.ofSeconds(30)).pollInterval(Duration.ofSeconds(1))
                        .untilAsserted(() -> assertThat(Http.get(management + "/actuator/health/readiness").statusCode()).isEqualTo(503));
                assertThat(Http.get(management + "/actuator/health/liveness").statusCode()).isEqualTo(200);
            }
        }
    }
}
