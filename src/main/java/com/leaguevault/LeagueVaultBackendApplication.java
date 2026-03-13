package com.leaguevault;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LeagueVaultBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(LeagueVaultBackendApplication.class, args);
	}

}
