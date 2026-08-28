package br.edu.infnet.ecommerce.pagamento.domain;

public interface ProcessadorCartao {

    AutorizacaoCartao autorizar(RequisicaoAutorizacao requisicao);
}
