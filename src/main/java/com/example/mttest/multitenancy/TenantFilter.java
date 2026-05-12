package com.example.mttest.multitenancy;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

/**
 * Servlet-Filter, der den X-Tenant-ID Header aus eingehenden Requests ausliest
 * und die Tenant-ID im TenantContext speichert.
 */
@Component
@Order(1)
public class TenantFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(TenantFilter.class);
    private static final String TENANT_HEADER = "X-Tenant-ID";

    private static final Set<String> VALID_TENANTS = Set.of(
            "africa", "antarctica", "asia", "europe",
            "north_america", "south_america", "oceania"
    );

    @Value("${app.default-tenant:europe}")
    private String defaultTenant;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // H2-Console und Actuator-Requests durchlassen
        String path = request.getRequestURI();
        if (path.startsWith("/h2-console")) {
            filterChain.doFilter(request, response);
            return;
        }

        String tenantId = request.getHeader(TENANT_HEADER);

        if (tenantId == null || tenantId.isBlank()) {
            // Wenn kein Header vorhanden, Default-Tenant verwenden
            tenantId = defaultTenant;
            log.debug("Kein X-Tenant-ID Header gefunden, verwende Default-Tenant: {}", tenantId);
        }

        tenantId = tenantId.trim().toLowerCase();

        if (!VALID_TENANTS.contains(tenantId)) {
            log.warn("Ungültiger Tenant-ID: {}", tenantId);
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.setContentType("application/json");
            response.getWriter().write(
                    "{\"error\":\"Ungültiger Tenant-ID: " + tenantId
                            + "\",\"validTenants\":" + VALID_TENANTS + "}"
            );
            return;
        }

        try {
            TenantContext.setTenantId(tenantId);
            log.debug("Tenant gesetzt: {}", tenantId);
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
