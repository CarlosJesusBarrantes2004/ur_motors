package com.urmotors.api.inventory.entity;

import com.urmotors.api.catalog.entity.Product;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(
        name = "purchase_receipt_items",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_purchase_receipt_item",
                        columnNames = {"purchase_receipt_id", "product_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class PurchaseReceiptItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "unit_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitCost;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "purchase_receipt_id", nullable = false)
    private PurchaseReceipt purchaseReceipt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    public PurchaseReceiptItem(
            PurchaseReceipt purchaseReceipt,
            Product product,
            Integer quantity,
            BigDecimal unitCost
    ) {
        this.purchaseReceipt = purchaseReceipt;
        this.product = product;
        this.quantity = quantity;
        this.unitCost = unitCost;

        calculateSubtotal();
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;

        calculateSubtotal();
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;

        calculateSubtotal();
    }

    @PrePersist
    @PreUpdate
    void validateAndCalculateSubtotal() {
        calculateSubtotal();
    }

    private void calculateSubtotal() {
        if (quantity == null || unitCost == null) {
            this.subtotal = BigDecimal.ZERO;
            return;
        }

        this.subtotal = unitCost
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
