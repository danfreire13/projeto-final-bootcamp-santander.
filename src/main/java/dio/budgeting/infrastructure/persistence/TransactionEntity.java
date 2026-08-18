package dio.budgeting.infrastructure.persistence;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionId;
import dio.budgeting.domain.TransactionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Modelo de persistencia (JPA). Fica isolado do dominio: quem faz a
 * conversao entre Transaction (dominio) e TransactionEntity (persistencia)
 * e o TransactionRepositoryImpl.
 */
@Entity
@Table(name = "transactions")
public class TransactionEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false)
    private LocalDateTime occurredAt;

    protected TransactionEntity() {
        // exigido pelo JPA
    }

    public TransactionEntity(UUID id, String description, BigDecimal amount,
                              TransactionType type, LocalDateTime occurredAt) {
        this.id = id;
        this.description = description;
        this.amount = amount;
        this.type = type;
        this.occurredAt = occurredAt;
    }

    public static TransactionEntity fromDomain(Transaction transaction) {
        return new TransactionEntity(
                transaction.getId().value(),
                transaction.getDescription(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getOccurredAt()
        );
    }

    public Transaction toDomain() {
        return new Transaction(
                new TransactionId(id),
                description,
                amount,
                type,
                occurredAt
        );
    }

    public UUID getId() { return id; }
    public TransactionType getType() { return type; }
}
