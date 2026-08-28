package br.edu.infnet.ecommerce.pagamento.application;

public record SolicitarPagamentoCommand(
        Long pedidoId,
        String formaPagamento,
        String numeroCartao
) {
}
