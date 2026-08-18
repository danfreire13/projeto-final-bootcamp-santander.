package dio.budgeting.infrastructure.ai;

import dio.budgeting.application.CreateTransactionUseCase;
import dio.budgeting.application.QueryTransactionsUseCase;
import dio.budgeting.application.dto.CreateTransactionCommand;
import dio.budgeting.application.dto.TransactionView;
import dio.budgeting.domain.TransactionType;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Funcoes reais da aplicacao expostas ao modelo de linguagem.
 * O @Tool descreve para a IA quando e como cada metodo deve ser chamado.
 * Repare que as tools NAO tem regra de negocio - elas apenas delegam
 * para os mesmos use cases usados pelo REST (TransactionController).
 */
@Component
public class BudgetingTools {

    private final CreateTransactionUseCase createTransactionUseCase;
    private final QueryTransactionsUseCase queryTransactionsUseCase;

    public BudgetingTools(CreateTransactionUseCase createTransactionUseCase,
                           QueryTransactionsUseCase queryTransactionsUseCase) {
        this.createTransactionUseCase = createTransactionUseCase;
        this.queryTransactionsUseCase = queryTransactionsUseCase;
    }

    @Tool(description = "Registra uma nova transacao financeira (receita ou despesa) no orcamento do usuario")
    public TransactionView registrarTransacao(
            String descricao,
            BigDecimal valor,
            TransactionType tipo) {
        return createTransactionUseCase.execute(new CreateTransactionCommand(descricao, valor, tipo));
    }

    @Tool(description = "Lista todas as transacoes financeiras ja registradas")
    public List<TransactionView> listarTransacoes() {
        return queryTransactionsUseCase.listAll();
    }

    @Tool(description = "Lista apenas as transacoes de um tipo especifico: RECEITA (INCOME) ou DESPESA (EXPENSE)")
    public List<TransactionView> listarTransacoesPorTipo(TransactionType tipo) {
        return queryTransactionsUseCase.listByType(tipo);
    }

    @Tool(description = "Consulta o saldo atual (soma de receitas menos despesas)")
    public BigDecimal consultarSaldo() {
        return queryTransactionsUseCase.balance();
    }
}
