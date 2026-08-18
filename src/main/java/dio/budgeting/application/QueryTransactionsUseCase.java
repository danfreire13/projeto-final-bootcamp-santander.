package dio.budgeting.application;

import dio.budgeting.application.dto.TransactionView;
import dio.budgeting.domain.TransactionRepository;
import dio.budgeting.domain.TransactionType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class QueryTransactionsUseCase {

    private final TransactionRepository repository;

    public QueryTransactionsUseCase(TransactionRepository repository) {
        this.repository = repository;
    }

    public List<TransactionView> listAll() {
        return repository.findAll().stream()
                .map(TransactionView::from)
                .toList();
    }

    public List<TransactionView> listByType(TransactionType type) {
        return repository.findByType(type).stream()
                .map(TransactionView::from)
                .toList();
    }

    public BigDecimal balance() {
        return repository.currentBalance();
    }
}
