package dio.budgeting.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidade de dominio pura. Nao conhece JPA, nao conhece Spring AI,
 * nao conhece HTTP - so as regras de negocio da transacao financeira.
 */
public class Transaction {

    private final TransactionId id;
    private final String description;
    private final BigDecimal amount;
    private final TransactionType type;
    private final LocalDateTime occurredAt;

    public Transaction(TransactionId id, String description, BigDecimal amount,
                        TransactionType type, LocalDateTime occurredAt) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("O valor da transacao deve ser maior que zero");
        }
        this.id = Objects.requireNonNull(id);
        this.description = Objects.requireNonNull(description, "descricao nao pode ser nula");
        this.amount = amount;
        this.type = Objects.requireNonNull(type);
        this.occurredAt = Objects.requireNonNullElse(occurredAt, LocalDateTime.now());
    }

    public static Transaction create(String description, BigDecimal amount, TransactionType type) {
        return new Transaction(TransactionId.newId(), description, amount, type, LocalDateTime.now());
    }

    /** Valor "assinado": positivo para receita, negativo para despesa - util para somar saldo. */
    public BigDecimal signedAmount() {
        return type == TransactionType.EXPENSE ? amount.negate() : amount;
    }

    public TransactionId getId() { return id; }
    public String getDescription() { return description; }
    public BigDecimal getAmount() { return amount; }
    public TransactionType getType() { return type; }
    public LocalDateTime getOccurredAt() { return occurredAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Transaction that)) return false;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
