package com.example.mttest.multitenancy;

/**
 * Hält die aktuelle Tenant-ID im ThreadLocal für den laufenden Request-Thread.
 * Wird vom TenantFilter gesetzt und vom MultiTenantRoutingDataSource gelesen.
 */
public final class TenantContext {

    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();

    private TenantContext() {
        // Utility-Klasse, keine Instanziierung
    }

    public static void setTenantId(String tenantId) {
        CURRENT_TENANT.set(tenantId);
    }

    public static String getTenantId() {
        return CURRENT_TENANT.get();
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}
