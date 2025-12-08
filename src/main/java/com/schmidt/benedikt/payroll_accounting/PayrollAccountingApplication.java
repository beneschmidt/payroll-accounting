package com.schmidt.benedikt.payroll_accounting;

import com.schmidt.benedikt.payroll_accounting.config.application.integrations.GoogleTimeRecordingsProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = {
        UserDetailsServiceAutoConfiguration.class
})
@EnableConfigurationProperties(GoogleTimeRecordingsProperties.class)
@EnableScheduling
public class PayrollAccountingApplication {

	public static void main(String[] args) {
		SpringApplication.run(PayrollAccountingApplication.class, args);
	}

}
