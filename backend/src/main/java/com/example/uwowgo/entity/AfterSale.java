package com.example.uwowgo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "after_sales")
public class AfterSale {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String afterSaleNo;
    private Long orderId;
    private Long orderItemId;
    private Long userId;
    private String serviceType;
    private String reason;

    @Column(precision = 10, scale = 2)
    private BigDecimal refundAmount;

    private String status;

    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime handledAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
