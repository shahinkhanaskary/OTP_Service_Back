package gov.mcit.otp.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

/** Publishes the validated role and records it once at startup. Role-specific beans are added by later phases. */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(OtpProperties.class)
public class RoleConfig {

    private static final Logger LOG = LoggerFactory.getLogger(RoleConfig.class);

    private final OtpProperties properties;

    public RoleConfig(OtpProperties properties) {
        this.properties = properties;
    }

    @EventListener(ApplicationReadyEvent.class)
    void announceRole() {
        LOG.info("otp-service started with role={}", properties.role().id());
    }
}
