package dio.budgeting.infrastructure.web;

import dio.budgeting.application.CreateTransactionUseCase;
import dio.budgeting.application.QueryTransactionsUseCase;
import dio.budgeting.application.dto.CreateTransactionCommand;
import dio.budgeting.application.dto.TransactionView;
import dio.budgeting.domain.TransactionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final CreateTransactionUseCase createTransactionUseCase;
    private final QueryTransactionsUseCase queryTransactionsUseCase;

    public TransactionController(CreateTransactionUseCase createTransactionUseCase,
                                  QueryTransactionsUseCase queryTransactionsUseCase) {
        this.createTransactionUseCase = createTransactionUseCase;
        this.queryTransactionsUseCase = queryTransactionsUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionView create(@Valid @RequestBody TransactionRequest request) {
        return createTransactionUseCase.execute(new CreateTransactionCommand(
                request.description(), request.amount(), request.type()
        ));
    }

    @GetMapping
    public List<TransactionView> list(@RequestParam(required = false) TransactionType type) {
        return type == null
                ? queryTransactionsUseCase.listAll()
                : queryTransactionsUseCase.listByType(type);
    }

    @GetMapping("/balance")
    public ResponseEntity<Map<String, BigDecimal>> balance() {
        return ResponseEntity.ok(Map.of("balance", queryTransactionsUseCase.balance()));
    }

    public record TransactionRequest(
            @NotBlank String description,
            @NotNull @Positive BigDecimal amount,
            @NotNull TransactionType type
    ) {
    }
}
