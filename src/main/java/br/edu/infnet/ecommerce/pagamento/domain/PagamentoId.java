package br.edu.infnet.ecommerce.pagamento.domain;

import java.util.Objects;
import java.util.UUID;

public record PagamentoId(String valor) {

    public PagamentoId {
        Objects.requireNonNull(valor, "O identificador do pagamento não pode ser nulo");
        if (valor.isBlank()) {
            throw new IllegalArgumentException("O identificador do pagamento não pode ser vazio");
        }
    }

    public static PagamentoId novo() {
        return new PagamentoId(UUID.randomUUID().toString());
    }

    public static PagamentoId de(String valor) {
        return new PagamentoId(valor);
    }

    @Override
    public String toString() {
        return valor;
    }
}
