package com.example.finance;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.context.PropertyPlaceholderAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.core.io.ClassPathResource;

import static org.assertj.core.api.Assertions.assertThat;

class MigrationConfigurationTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    PropertyPlaceholderAutoConfiguration.class,
                    DataSourceAutoConfiguration.class,
                    FlywayAutoConfiguration.class
            ))
            .withPropertyValues(
                    "spring.datasource.url=jdbc:postgresql://localhost:5432/finance_dev",
                    "spring.datasource.username=finance_app",
                    "spring.datasource.password=finance_app",
                    "spring.flyway.enabled=false",
                    "spring.flyway.locations=classpath:db/migration",
                    "spring.jpa.hibernate.ddl-auto=validate"
            );

    @Test
    void migrationScriptIsPackagedOnClasspath() {
        assertThat(new ClassPathResource(
                "db/migration/V1__create_schema_migration_baseline.sql").exists()).isTrue();
    }

    @Test
    void migrationConfigurationCanBeExplicitlyDisabledForIsolatedConfigurationTest() {
        contextRunner.run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context.getEnvironment().getProperty("spring.flyway.enabled")).isEqualTo("false");
            assertThat(context.getEnvironment().getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");
        });
    }
}