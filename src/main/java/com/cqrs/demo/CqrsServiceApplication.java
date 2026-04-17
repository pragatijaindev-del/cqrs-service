package com.cqrs.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // enabling batch jobs
public class CqrsServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(CqrsServiceApplication.class, args);
	}

}
