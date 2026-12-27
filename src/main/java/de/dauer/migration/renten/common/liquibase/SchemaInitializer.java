package de.dauer.migration.renten.common.liquibase;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

@Component
public class SchemaInitializer implements BeanPostProcessor {

    @Value("${spring.datasource.business.default-schema}")
    private String schemaName;

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof DataSource) {
            DataSource dataSource = (DataSource) bean;
            try {
                Connection conn = dataSource.getConnection();
                Statement statement = conn.createStatement();
                if (beanName.equals("businessDataSource")) {
                    statement.execute(String.format("CREATE SCHEMA IF NOT EXISTS %s", schemaName));
                } else  {
                    statement.execute(String.format("CREATE SCHEMA IF NOT EXISTS %s", "CAMUNDA_SERVICE"));
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        return bean;
    }
}