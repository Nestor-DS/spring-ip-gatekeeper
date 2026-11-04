package com.ndsp.groogy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GroogyApplication {

	public static void main(String[] args) {
		SpringApplication.run(GroogyApplication.class, args);
	}

}
