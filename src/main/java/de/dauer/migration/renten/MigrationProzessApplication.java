package de.dauer.migration.renten;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"de.dauer.migration.renten.antrag",
        "de.dauer.migration.renten.common",
        "de.dauer.migration.renten.luba"})
public class MigrationProzessApplication {

	public static void main(String[] args) {
		SpringApplication.run(MigrationProzessApplication.class, args);
	}

}
