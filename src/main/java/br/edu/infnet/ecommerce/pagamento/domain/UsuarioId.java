package br.edu.infnet.ecommerce.pagamento.domain;

import java.util.Objects;

public record UsuarioId(Long valor) {

    public UsuarioId {
        Objects.requireNonNull(valor, "O identificador do usuário não pode ser nulo");
    }

    public static UsuarioId de(Long valor) {
        return new UsuarioId(valor);
    }

    @Override
    public String toString() {
        return String.valueOf(valor);
    }
}
