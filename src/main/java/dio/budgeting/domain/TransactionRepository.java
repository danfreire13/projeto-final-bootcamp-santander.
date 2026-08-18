package dio.budgeting.domain;

import java.math.BigDecimal;
import java.util.List;

/**
 * Porta do dominio (Repository pattern). A implementacao concreta
 * (JPA, memoria, etc.) fica na camada de infrastructure.
 */
public interface TransactionRepository {

    Transaction save(Transaction transaction);

    List<Transaction> findAll();

    List<Transaction> findByType(TransactionType type);

    BigDecimal currentBalance();
}
