package dio.budgeting.application.dto;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionView(
        String id,
        String description,
        BigDecimal amount,
        TransactionType type,
        LocalDateTime occurredAt
) {
    public static TransactionView from(Transaction transaction) {
        return new TransactionView(
                transaction.getId().toString(),
                transaction.getDescription(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getOccurredAt()
        );
    }
}
