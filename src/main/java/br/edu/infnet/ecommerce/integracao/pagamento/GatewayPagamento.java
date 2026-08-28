package br.edu.infnet.ecommerce.integracao.pagamento;

public interface GatewayPagamento {

    ResultadoPagamento cobrar(SolicitacaoPagamento solicitacao);
}
