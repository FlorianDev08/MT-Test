package com.example.mttest.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Bindet die Tenant-Konfiguration aus application.yml.
 * Jeder Tenant hat eine ID, JDBC-URL, Username, Passwort und Driver.
 */
@ConfigurationProperties(prefix = "app")
public class TenantDataSourceProperties {

    private String defaultTenant = "europe";
    private List<TenantProperties> tenants;

    public String getDefaultTenant() {
        return defaultTenant;
    }

    public void setDefaultTenant(String defaultTenant) {
        this.defaultTenant = defaultTenant;
    }

    public List<TenantProperties> getTenants() {
        return tenants;
    }

    public void setTenants(List<TenantProperties> tenants) {
        this.tenants = tenants;
    }

    public static class TenantProperties {
        private String id;
        private String url;
        private String username = "sa";
        private String password = "";
        private String driverClassName = "org.h2.Driver";

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getDriverClassName() {
            return driverClassName;
        }

        public void setDriverClassName(String driverClassName) {
            this.driverClassName = driverClassName;
        }
    }
}
