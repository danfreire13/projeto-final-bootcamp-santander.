package dio.budgeting.domain;

import java.util.Objects;
import java.util.UUID;

/**
 * Identificador fortemente tipado, evita passar um UUID "cru" e confundir
 * com o id de outra entidade.
 */
public record TransactionId(UUID value) {

    public TransactionId {
        Objects.requireNonNull(value, "value nao pode ser nulo");
    }

    public static TransactionId newId() {
        return new TransactionId(UUID.randomUUID());
    }

    public static TransactionId of(String raw) {
        return new TransactionId(UUID.fromString(raw));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
