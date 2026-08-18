package dio.budgeting.application;

import dio.budgeting.application.dto.CreateTransactionCommand;
import dio.budgeting.application.dto.TransactionView;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.stereotype.Service;

/**
 * Use case usado tanto pelo endpoint REST quanto pela Tool de IA
 * (mesma logica de negocio, duas portas de entrada diferentes).
 */
@Service
public class CreateTransactionUseCase {

    private final TransactionRepository repository;

    public CreateTransactionUseCase(TransactionRepository repository) {
        this.repository = repository;
    }

    public TransactionView execute(CreateTransactionCommand command) {
        Transaction transaction = Transaction.create(
                command.description(),
                command.amount(),
                command.type()
        );
        Transaction saved = repository.save(transaction);
        return TransactionView.from(saved);
    }
}
