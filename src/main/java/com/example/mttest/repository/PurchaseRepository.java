package com.example.mttest.repository;

import com.example.mttest.model.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository für Kauf-Operationen.
 * Die Routing-DataSource sorgt automatisch dafür, dass Abfragen
 * an die richtige Tenant-Datenbank gehen.
 */
@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    List<Purchase> findByCustomerEmail(String customerEmail);

    List<Purchase> findByCustomerNameContainingIgnoreCase(String customerName);

    List<Purchase> findByProductNameContainingIgnoreCase(String productName);
}
