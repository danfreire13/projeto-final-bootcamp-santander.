package dio.budgeting;

import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    @Test
    void deveCriarTransacaoDeReceitaComValorPositivo() {
        Transaction transaction = Transaction.create("Salario", new BigDecimal("1000"), TransactionType.INCOME);

        assertEquals(new BigDecimal("1000"), transaction.signedAmount());
    }

    @Test
    void deveCriarTransacaoDeDespesaComValorNegativoNoSaldo() {
        Transaction transaction = Transaction.create("Mercado", new BigDecimal("50"), TransactionType.EXPENSE);

        assertEquals(new BigDecimal("-50"), transaction.signedAmount());
    }

    @Test
    void naoDevePermitirValorMenorOuIgualAZero() {
        assertThrows(IllegalArgumentException.class, () ->
                Transaction.create("Invalido", BigDecimal.ZERO, TransactionType.EXPENSE));
    }
}
