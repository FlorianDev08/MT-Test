package com.example.mttest.controller;

import com.example.mttest.dto.PurchaseRequest;
import com.example.mttest.model.Purchase;
import com.example.mttest.multitenancy.TenantContext;
import com.example.mttest.service.PurchaseService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST-Controller fuer Kauf-Operationen.
 * Die Tenant-Auswahl erfolgt ueber den X-Tenant-ID Header (siehe TenantFilter).
 */
@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {

    private static final Logger log = LoggerFactory.getLogger(PurchaseController.class);
    private final PurchaseService purchaseService;

    public PurchaseController(PurchaseService purchaseService) {
        this.purchaseService = purchaseService;
    }

    @GetMapping
    public ResponseEntity<List<Purchase>> getAll() {
        log.debug("GET /api/purchases - Tenant: {}", TenantContext.getTenantId());
        return ResponseEntity.ok(purchaseService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Purchase> getById(@PathVariable Long id) {
        log.debug("GET /api/purchases/{} - Tenant: {}", id, TenantContext.getTenantId());
        return ResponseEntity.ok(purchaseService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Purchase> create(@Valid @RequestBody PurchaseRequest request) {
        log.info("POST /api/purchases - Tenant: {}", TenantContext.getTenantId());
        Purchase created = purchaseService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Purchase> update(@PathVariable Long id,
                                           @Valid @RequestBody PurchaseRequest request) {
        log.info("PUT /api/purchases/{} - Tenant: {}", id, TenantContext.getTenantId());
        return ResponseEntity.ok(purchaseService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("DELETE /api/purchases/{} - Tenant: {}", id, TenantContext.getTenantId());
        purchaseService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<Purchase>> searchByEmail(@RequestParam String email) {
        log.debug("GET /api/purchases/search?email={} - Tenant: {}", email, TenantContext.getTenantId());
        return ResponseEntity.ok(purchaseService.findByCustomerEmail(email));
    }
}
