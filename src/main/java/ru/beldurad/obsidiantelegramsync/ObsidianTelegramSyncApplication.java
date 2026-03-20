package ru.beldurad.obsidiantelegramsync;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class ObsidianTelegramSyncApplication {

	public static void main(String[] args) {
		SpringApplication.run(ObsidianTelegramSyncApplication.class, args);
	}

}
