package com.example.mttest.config;

import com.example.mttest.multitenancy.MultiTenantRoutingDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * Erstellt für jeden konfigurierten Tenant eine eigene DataSource
 * und konfiguriert die MultiTenantRoutingDataSource.
 */
@Configuration
public class DataSourceConfig {

    private static final Logger log = LoggerFactory.getLogger(DataSourceConfig.class);

    private final TenantDataSourceProperties tenantProperties;

    public DataSourceConfig(TenantDataSourceProperties tenantProperties) {
        this.tenantProperties = tenantProperties;
    }

    @Bean
    public DataSource dataSource() {
        MultiTenantRoutingDataSource routingDataSource = new MultiTenantRoutingDataSource();

        Map<Object, Object> targetDataSources = new HashMap<>();
        DataSource defaultDataSource = null;

        for (TenantDataSourceProperties.TenantProperties tenant : tenantProperties.getTenants()) {
            DataSource ds = createDataSource(tenant);
            targetDataSources.put(tenant.getId(), ds);
            log.info("DataSource erstellt für Tenant: {} -> {}", tenant.getId(), tenant.getUrl());

            if (tenant.getId().equals(tenantProperties.getDefaultTenant())) {
                defaultDataSource = ds;
            }
        }

        routingDataSource.setTargetDataSources(targetDataSources);

        if (defaultDataSource != null) {
            routingDataSource.setDefaultTargetDataSource(defaultDataSource);
            log.info("Default-Tenant DataSource gesetzt: {}", tenantProperties.getDefaultTenant());
        }

        routingDataSource.afterPropertiesSet();
        return routingDataSource;
    }

    /**
     * Stellt die Map aller Tenant-DataSources bereit (wird von LiquibaseConfig verwendet).
     */
    @Bean
    public Map<String, DataSource> tenantDataSources() {
        Map<String, DataSource> dataSources = new HashMap<>();
        for (TenantDataSourceProperties.TenantProperties tenant : tenantProperties.getTenants()) {
            dataSources.put(tenant.getId(), createDataSource(tenant));
        }
        return dataSources;
    }

    private DataSource createDataSource(TenantDataSourceProperties.TenantProperties tenant) {
        return DataSourceBuilder.create()
                .url(tenant.getUrl())
                .username(tenant.getUsername())
                .password(tenant.getPassword())
                .driverClassName(tenant.getDriverClassName())
                .build();
    }
}
