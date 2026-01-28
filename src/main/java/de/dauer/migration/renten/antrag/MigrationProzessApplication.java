package de.dauer.migration.renten.antrag;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"de.dauer.migration.renten.antrag", "de.dauer.migration.renten.common"})
public class MigrationProzessApplication {

	public static void main(String[] args) {
		SpringApplication.run(MigrationProzessApplication.class, args);
	}

}
