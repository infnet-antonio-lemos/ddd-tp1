package br.edu.infnet.ecommerce.integracao.pagamento;

public record ResultadoPagamento(
        boolean aprovado,
        String pagamentoId,
        String status,
        String motivo,
        String codigoAutorizacao
) {
}
