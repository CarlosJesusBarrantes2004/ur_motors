package com.urmotors.api.inventory.entity;

import com.urmotors.api.catalog.entity.Product;
import com.urmotors.api.staff.entity.Employee;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchase_receipts")
@Getter
@Setter
@NoArgsConstructor
public class PurchaseReceipt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "total_cost", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalCost;

    @Column(name = "received_at")
    private LocalDate receivedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "received_by_employee_id", nullable = false)
    private Employee receivedBy;

    @OneToMany(
            mappedBy = "purchaseReceipt",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<PurchaseReceiptItem> items = new ArrayList<>();

    public void addItem(
            Product product,
            Integer quantity,
            BigDecimal unitCost
    ) {
        PurchaseReceiptItem item = new PurchaseReceiptItem(
                this,
                product,
                quantity,
                unitCost
        );

        items.add(item);

        calculateTotalCost();
    }

    public void removeItem(PurchaseReceiptItem item) {
        items.remove(item);
        item.setPurchaseReceipt(null);
        calculateTotalCost();
    }

    @PrePersist
    @PreUpdate
    void recalculateTotal() {
        calculateTotalCost();
    }

    private void calculateTotalCost() {
        this.totalCost = items.stream()
                .map(PurchaseReceiptItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }
}
