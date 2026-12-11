package com.example.myproject.twd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.TimeZone;

@SpringBootApplication
@EnableScheduling
public class TwdApplication {

	public static void main(String[] args) {
		String timezone = System.getenv("APP_TIMEZONE");
		if (timezone == null || timezone.isBlank()) {
			timezone = "Asia/Phnom_Penh";
		}
		TimeZone.setDefault(TimeZone.getTimeZone(timezone));
		SpringApplication.run(TwdApplication.class, args);
	}

}
