package br.edu.infnet.ecommerce.pagamento.domain;

public record RequisicaoAutorizacao(
        PagamentoId pagamentoId,
        Dinheiro valor,
        NumeroCartao cartao
) {
}
