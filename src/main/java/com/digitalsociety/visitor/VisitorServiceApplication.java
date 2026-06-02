package com.digitalsociety.visitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class VisitorServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(VisitorServiceApplication.class, args);
	}

}
