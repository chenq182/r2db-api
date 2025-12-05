package com.riskbird.r2db_api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class R2dbApiApplication {
	private static final Logger LOGGER = LoggerFactory.getLogger(R2dbApiApplication.class);

	public static void main(String[] args) {
		LOGGER.info("Starting R2DB API Application");
		SpringApplication.run(R2dbApiApplication.class, args);
	}

}
