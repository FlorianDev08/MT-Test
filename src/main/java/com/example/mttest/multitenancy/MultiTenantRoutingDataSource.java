package com.example.mttest.multitenancy;

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

/**
 * Routing-DataSource, die anhand des aktuellen Tenants (aus TenantContext)
 * die richtige Datenbank-Verbindung auswählt.
 */
public class MultiTenantRoutingDataSource extends AbstractRoutingDataSource {

    @Override
    protected Object determineCurrentLookupKey() {
        return TenantContext.getTenantId();
    }
}
