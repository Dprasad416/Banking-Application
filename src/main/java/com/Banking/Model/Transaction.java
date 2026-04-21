package com.banking.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transactions")
@EntityListeners(AuditingEntityListener.class)
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Transaction {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;

    @Column(nullable = false, unique = true) private String referenceNumber;

    @Enumerated(EnumType.STRING) @Column(nullable = false) private TransactionType transactionType;

    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;

    @Column(nullable = false) @Builder.Default private String currency = "USD";

    @Column(precision = 19, scale = 2) private BigDecimal balanceAfter;

    @Enumerated(EnumType.STRING) @Column(nullable = false) @Builder.Default
    private TransactionStatus status = TransactionStatus.PENDING;

    private String description;
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_account_id")
    @ToString.Exclude @EqualsAndHashCode.Exclude
    private Account sourceAccount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_account_id")
    @ToString.Exclude @EqualsAndHashCode.Exclude
    private Account destinationAccount;

    @CreatedDate @Column(updatable = false) private LocalDateTime createdAt;
    private LocalDateTime processedAt;

    @PrePersist
    public void generateReferenceNumber() {
        if (this.referenceNumber == null) {
            this.referenceNumber = "TXN" + UUID.randomUUID().toString().replace("-", "").substring(0, 14).toUpperCase();
        }
    }

    public enum TransactionType { DEPOSIT, WITHDRAWAL, TRANSFER, PAYMENT, INTEREST, FEE, REVERSAL }
    public enum TransactionStatus { PENDING, COMPLETED, FAILED, REVERSED, CANCELLED }
}
