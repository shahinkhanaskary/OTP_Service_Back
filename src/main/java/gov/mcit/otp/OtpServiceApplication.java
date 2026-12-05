package gov.mcit.otp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Central OTP Service entry point. The runtime role (api / worker / admin) is chosen by OTP_ROLE (see config.OtpProperties). */
@SpringBootApplication
public class OtpServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OtpServiceApplication.class, args);
    }
}
