package com.example.mttest.config;

import liquibase.integration.spring.SpringLiquibase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.Map;

/**
 * Führt Liquibase-Migrationen auf allen Tenant-Datenbanken beim Anwendungsstart aus.
 * Die Standard-AutoConfiguration von Spring Boot ist deaktiviert (spring.liquibase.enabled=false),
 * da wir manuell über alle Tenants iterieren müssen.
 */
@Configuration
public class LiquibaseConfig {

    private static final Logger log = LoggerFactory.getLogger(LiquibaseConfig.class);
    private static final String CHANGELOG_PATH = "classpath:db/changelog/db.changelog-master.xml";

    @Bean
    public ApplicationRunner liquibaseMigrationRunner(Map<String, DataSource> tenantDataSources) {
        return args -> {
            log.info("=== Starte Liquibase-Migrationen für {} Tenant-Datenbanken ===",
                    tenantDataSources.size());

            for (Map.Entry<String, DataSource> entry : tenantDataSources.entrySet()) {
                String tenantId = entry.getKey();
                DataSource dataSource = entry.getValue();

                log.info("Migriere Tenant-Datenbank: {}", tenantId);
                try {
                    SpringLiquibase liquibase = new SpringLiquibase();
                    liquibase.setDataSource(dataSource);
                    liquibase.setChangeLog(CHANGELOG_PATH);
                    liquibase.setShouldRun(true);
                    liquibase.afterPropertiesSet();
                    log.info("Migration erfolgreich für Tenant: {}", tenantId);
                } catch (Exception e) {
                    log.error("Migration fehlgeschlagen für Tenant: {}", tenantId, e);
                    throw new RuntimeException(
                            "Liquibase-Migration fehlgeschlagen für Tenant: " + tenantId, e);
                }
            }

            log.info("=== Alle Liquibase-Migrationen abgeschlossen ===");
        };
    }
}
