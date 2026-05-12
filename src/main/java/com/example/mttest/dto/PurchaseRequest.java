package com.example.mttest.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO für eingehende Kauf-Requests mit Bean Validation.
 */
public class PurchaseRequest {

    @NotBlank(message = "Kundenname darf nicht leer sein")
    private String customerName;

    @NotBlank(message = "Kunden-E-Mail darf nicht leer sein")
    @Email(message = "Ungültige E-Mail-Adresse")
    private String customerEmail;

    @NotBlank(message = "Produktname darf nicht leer sein")
    private String productName;

    @NotNull(message = "Menge darf nicht null sein")
    @Positive(message = "Menge muss positiv sein")
    private Integer quantity;

    @NotNull(message = "Einzelpreis darf nicht null sein")
    @Positive(message = "Einzelpreis muss positiv sein")
    private BigDecimal pricePerUnit;

    @NotBlank(message = "Währung darf nicht leer sein")
    @Size(min = 3, max = 3, message = "Währung muss ein 3-stelliger ISO 4217 Code sein")
    private String currency;

    private LocalDateTime purchaseDate;

    // --- Getter und Setter ---

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPricePerUnit() {
        return pricePerUnit;
    }

    public void setPricePerUnit(BigDecimal pricePerUnit) {
        this.pricePerUnit = pricePerUnit;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDateTime purchaseDate) {
        this.purchaseDate = purchaseDate;
    }
}
