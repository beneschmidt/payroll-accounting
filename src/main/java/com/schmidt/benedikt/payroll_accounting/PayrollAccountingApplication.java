package com.schmidt.benedikt.payroll_accounting;

import com.schmidt.benedikt.payroll_accounting.config.external.GoogleTimeRecordingsProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(GoogleTimeRecordingsProperties.class)
public class PayrollAccountingApplication {

	public static void main(String[] args) {
		SpringApplication.run(PayrollAccountingApplication.class, args);
	}

}
