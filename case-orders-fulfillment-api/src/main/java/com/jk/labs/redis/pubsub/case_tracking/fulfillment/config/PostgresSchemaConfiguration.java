package com.jk.labs.redis.pubsub.case_tracking.fulfillment.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

@Configuration
@Profile("local-postgres")
public class PostgresSchemaConfiguration {

    @Bean
    public static BeanFactoryPostProcessor liquibaseDependsOnSchemaCreator() {
        return beanFactory -> {
            if (!beanFactory.containsBeanDefinition("liquibase")) {
                return;
            }
            var definition = beanFactory.getBeanDefinition("liquibase");
            List<String> dependsOn = new ArrayList<>();
            if (definition.getDependsOn() != null) {
                dependsOn.addAll(Arrays.asList(definition.getDependsOn()));
            }
            dependsOn.add("postgresSchemaCreator");
            definition.setDependsOn(dependsOn.toArray(String[]::new));
        };
    }

    @Bean
    public PostgresSchemaCreator postgresSchemaCreator(
            DataSource dataSource,
            @Value("${app.db.schema}") String schema) {
        return new PostgresSchemaCreator(dataSource, schema);
    }
}

class PostgresSchemaCreator implements InitializingBean {

    private static final Pattern SCHEMA_NAME = Pattern.compile("[a-z][a-z0-9_]*");

    private final DataSource dataSource;
    private final String schema;

    PostgresSchemaCreator(DataSource dataSource, String schema) {
        this.dataSource = dataSource;
        this.schema = schema;
    }

    @Override
    public void afterPropertiesSet() throws SQLException {
        if (!SCHEMA_NAME.matcher(schema).matches()) {
            throw new IllegalArgumentException("Unsupported schema name: " + schema);
        }
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE SCHEMA IF NOT EXISTS " + schema);
        }
    }
}
