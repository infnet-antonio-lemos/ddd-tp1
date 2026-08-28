package br.edu.infnet.ecommerce.pagamento.domain;

import java.util.Objects;

public record PedidoId(Long valor) {

    public PedidoId {
        Objects.requireNonNull(valor, "O identificador do pedido não pode ser nulo");
    }

    public static PedidoId de(Long valor) {
        return new PedidoId(valor);
    }

    @Override
    public String toString() {
        return String.valueOf(valor);
    }
}
