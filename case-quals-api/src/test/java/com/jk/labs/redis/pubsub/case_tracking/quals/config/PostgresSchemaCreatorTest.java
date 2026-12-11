package com.jk.labs.redis.pubsub.case_tracking.quals.config;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PostgresSchemaCreatorTest {

    @Test
    void createsSchemaWhenMissingAndKeepsItOnRepeat() throws Exception {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.h2.Driver");
        dataSource.setUrl("jdbc:h2:mem:schema_creator;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
        PostgresSchemaCreator creator = new PostgresSchemaCreator(dataSource, "case_qual_db");

        creator.afterPropertiesSet();
        creator.afterPropertiesSet();

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(
                     "SELECT COUNT(*) FROM information_schema.schemata WHERE schema_name = 'case_qual_db'")) {
            resultSet.next();
            assertEquals(1, resultSet.getInt(1));
        }
    }

    @Test
    void rejectsSchemaNamesThatAreNotIdentifiers() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.h2.Driver");
        dataSource.setUrl("jdbc:h2:mem:schema_creator_invalid;DB_CLOSE_DELAY=-1");
        PostgresSchemaCreator creator = new PostgresSchemaCreator(dataSource, "case-qual");

        assertThrows(IllegalArgumentException.class, creator::afterPropertiesSet);
    }
}
