package com.museo.smithsonian;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
public class MuseoSmithsonianoApplication extends SpringBootServletInitializer {

	public static void main(String[] args) {
		SpringApplication.run(MuseoSmithsonianoApplication.class, args);
	}

	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		return application.sources(MuseoSmithsonianoApplication.class);
	}
}
