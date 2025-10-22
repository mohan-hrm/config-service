package com.preclinical.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

@SpringBootApplication
@EnableConfigServer
public class ConfigServiceApplication {

	public static void main(String[] args) {
		System.out.println("VAULT_TOKEN from env: " + System.getenv("VAULT_TOKEN"));
		SpringApplication.run(ConfigServiceApplication.class, args);
	}

}
