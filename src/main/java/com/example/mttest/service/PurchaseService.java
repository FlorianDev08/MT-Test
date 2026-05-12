package com.example.mttest.service;

import com.example.mttest.dto.PurchaseRequest;
import com.example.mttest.model.Purchase;
import com.example.mttest.multitenancy.TenantContext;
import com.example.mttest.repository.PurchaseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PurchaseService {

    private static final Logger log = LoggerFactory.getLogger(PurchaseService.class);
    private final PurchaseRepository purchaseRepository;

    public PurchaseService(PurchaseRepository purchaseRepository) {
        this.purchaseRepository = purchaseRepository;
    }

    @Transactional(readOnly = true)
    public List<Purchase> findAll() {
        log.debug("Alle Kaeufe abrufen fuer Tenant: {}", TenantContext.getTenantId());
        return purchaseRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Purchase findById(Long id) {
        String tenant = TenantContext.getTenantId();
        return purchaseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Kauf mit ID " + id + " nicht gefunden (Tenant: " + tenant + ")"));
    }

    public Purchase create(PurchaseRequest request) {
        String tenant = TenantContext.getTenantId();
        log.info("Neuen Kauf anlegen fuer Tenant: {}", tenant);
        Purchase purchase = new Purchase();
        mapRequestToEntity(request, purchase);
        purchase.setContinent(tenant);
        return purchaseRepository.save(purchase);
    }

    public Purchase update(Long id, PurchaseRequest request) {
        String tenant = TenantContext.getTenantId();
        log.info("Kauf {} aktualisieren fuer Tenant: {}", id, tenant);
        Purchase purchase = findById(id);
        mapRequestToEntity(request, purchase);
        return purchaseRepository.save(purchase);
    }

    public void delete(Long id) {
        String tenant = TenantContext.getTenantId();
        log.info("Kauf {} loeschen fuer Tenant: {}", id, tenant);
        Purchase purchase = findById(id);
        purchaseRepository.delete(purchase);
    }

    @Transactional(readOnly = true)
    public List<Purchase> findByCustomerEmail(String email) {
        return purchaseRepository.findByCustomerEmail(email);
    }

    private void mapRequestToEntity(PurchaseRequest req, Purchase p) {
        p.setCustomerName(req.getCustomerName());
        p.setCustomerEmail(req.getCustomerEmail());
        p.setProductName(req.getProductName());
        p.setQuantity(req.getQuantity());
        p.setPricePerUnit(req.getPricePerUnit());
        p.setCurrency(req.getCurrency());
        if (req.getPurchaseDate() != null) {
            p.setPurchaseDate(req.getPurchaseDate());
        }
    }
}
