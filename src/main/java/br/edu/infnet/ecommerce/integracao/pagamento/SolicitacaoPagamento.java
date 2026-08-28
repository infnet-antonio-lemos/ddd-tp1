package br.edu.infnet.ecommerce.integracao.pagamento;

public record SolicitacaoPagamento(
        Long pedidoId,
        String formaPagamento,
        String numeroCartao
) {
}
