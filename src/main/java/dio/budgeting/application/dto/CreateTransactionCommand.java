package dio.budgeting.application.dto;

import dio.budgeting.domain.TransactionType;

import java.math.BigDecimal;

public record CreateTransactionCommand(
        String description,
        BigDecimal amount,
        TransactionType type
) {
}
