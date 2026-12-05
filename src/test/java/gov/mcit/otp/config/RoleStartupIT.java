package gov.mcit.otp.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import gov.mcit.otp.OtpServiceApplication;
import gov.mcit.otp.support.Http;
import gov.mcit.otp.support.Verifies;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.postgresql.PostgreSQLContainer;

/** Exit criterion 2 (part 1): each runtime role starts and reports liveness and readiness UP. */
@Verifies({"FR-OBS-006", "NFR-DEP-002"})
class RoleStartupIT {

    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");

    @BeforeAll
    static void start() {
        POSTGRES.start();
    }

    @AfterAll
    static void stop() {
        POSTGRES.stop();
    }

    /**
     * Command-line arguments are used on purpose: SpringApplicationBuilder.properties() sets the lowest-precedence
     * default properties, which application.yml would override.
     */
    private static String[] args(String role) {
        return new String[] {
                "--otp.role=" + role,
                "--server.port=0",
                "--management.server.port=0",
                "--spring.datasource.url=" + POSTGRES.getJdbcUrl(),
                "--spring.datasource.username=" + POSTGRES.getUsername(),
                "--spring.datasource.password=" + POSTGRES.getPassword()};
    }

    private static ConfigurableApplicationContext run(String role) {
        return new SpringApplicationBuilder(OtpServiceApplication.class).run(args(role));
    }

    @ParameterizedTest
    @ValueSource(strings = {"api", "worker", "admin"})
    void roleStartsAndIsReady(String role) {
        try (ConfigurableApplicationContext ctx = run(role)) {
            String management = "http://localhost:" + ctx.getEnvironment().getProperty("local.management.port");

            HttpResponse<String> liveness = Http.get(management + "/actuator/health/liveness");
            HttpResponse<String> readiness = Http.get(management + "/actuator/health/readiness");

            assertThat(liveness.statusCode()).isEqualTo(200);
            assertThat(readiness.statusCode()).isEqualTo(200);
            assertThat(readiness.body()).contains("\"status\":\"UP\"");
            assertThat(Http.get(management + "/actuator/prometheus").statusCode()).isEqualTo(200);
        }
    }

    @Test
    void missingRoleStopsTheStartup() {
        assertThatThrownBy(() -> run("").close()).isInstanceOf(Exception.class);
    }

    @Test
    void unknownRoleStopsTheStartup() {
        assertThatThrownBy(() -> run("billing").close()).isInstanceOf(Exception.class);
    }
}
