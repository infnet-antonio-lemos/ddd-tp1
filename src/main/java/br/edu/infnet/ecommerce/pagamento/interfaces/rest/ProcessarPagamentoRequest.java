package br.edu.infnet.ecommerce.pagamento.interfaces.rest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProcessarPagamentoRequest(
        @NotNull Long pedidoId,
        @NotBlank String formaPagamento,
        @NotBlank String numeroCartao
) {
}
