package com.igniscore.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class IgniscoreApplication {

	public static void main(String[] args) {
		SpringApplication.run(IgniscoreApplication.class, args);
	}

}
