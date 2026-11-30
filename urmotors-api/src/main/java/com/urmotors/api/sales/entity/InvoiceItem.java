package com.urmotors.api.sales.entity;

import com.urmotors.api.catalog.entity.Product;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(
        name = "invoice_items",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_invoice_item",
                        columnNames = {"invoice_id", "product_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class InvoiceItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    public InvoiceItem(
            Invoice invoice,
            Product product,
            Integer quantity,
            BigDecimal unitPrice
    ) {
        this.invoice = invoice;
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = unitPrice;

        calculateSubtotal();
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;

        calculateSubtotal();
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;

        calculateSubtotal();
    }

    @PrePersist
    @PreUpdate
    void validateAndCalculateSubtotal() {
        calculateSubtotal();
    }

    private void calculateSubtotal() {
        if (quantity == null || unitPrice == null) {
            this.subtotal = BigDecimal.ZERO;
            return;
        }

        this.subtotal = unitPrice
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
