package br.edu.infnet.ecommerce.pagamento.interfaces.rest;

import java.time.LocalDateTime;

public record ErroPagamento(
        int status,
        String erro,
        String mensagem,
        LocalDateTime instante
) {
}
