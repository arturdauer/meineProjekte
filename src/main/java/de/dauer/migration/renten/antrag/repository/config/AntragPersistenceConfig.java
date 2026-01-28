package de.dauer.migration.renten.antrag.repository.config;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.cfg.JdbcSettings;
import org.hibernate.cfg.SchemaToolingSettings;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;
import org.springframework.core.env.Environment;

@Configuration(proxyBeanMethods = true)
@EnableJpaRepositories(
        basePackages = "de.dauer.migration.renten.antrag",
        entityManagerFactoryRef = "antragEntityManagerFactory",
        transactionManagerRef = "antragTransactionManager"
)
public class AntragPersistenceConfig {

    @Inject
    private Environment env;

    @Bean("antragDatasourceProperties")
    @Primary
    @ConfigurationProperties(prefix = "datasource.business")
    public DataSourceProperties dataSourceAntragProperties() {
        return new DataSourceProperties();
    }

    @Primary
    @Bean(name = "antragDataSource")
    public DataSource antragDataSource(final @Qualifier(
            "antragDatasourceProperties") DataSourceProperties dataSourceProperties) {
        return dataSourceProperties.initializeDataSourceBuilder().build();
    }


    @Primary
    @Bean("antragEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean antragEntityManagerFactory(EntityManagerFactoryBuilder builder,
                                                                             @Qualifier("antragDataSource") DataSource dataSource) {
        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.dialect", env.getProperty("datasource.business.jpa.properties.hibernate.dialect"));
        properties.put(JdbcSettings.SHOW_SQL, env.getProperty("datasource.business.jpa.properties.hibernate.show_sql", "false"));
        properties.put(SchemaToolingSettings.HBM2DDL_AUTO, env.getProperty("datasource.business.jpa.properties.hibernate.hbm2ddl.auto", "none"));

        return builder
                .dataSource(dataSource)
                .properties(properties)
                .packages("de.dauer.migration.renten.antrag.repository")
                .persistenceUnit("antrag-persistenceUnit")
                .build();
    }

    @Primary
    @Bean("antragTransactionManager")
    public PlatformTransactionManager antragTransactionManager(
            @Qualifier("antragEntityManagerFactory")EntityManagerFactory factory
    ) {
        return new JpaTransactionManager(factory);
    }



}
