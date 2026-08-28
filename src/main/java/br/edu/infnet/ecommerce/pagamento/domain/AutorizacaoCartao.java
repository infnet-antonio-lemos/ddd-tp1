package br.edu.infnet.ecommerce.pagamento.domain;

/** Resposta da operadora, traduzida para a linguagem do domínio. */
public record AutorizacaoCartao(
        boolean aprovada,
        String codigoAutorizacao,
        MotivoRecusa motivoRecusa
) {

    public static AutorizacaoCartao aprovada(String codigoAutorizacao) {
        return new AutorizacaoCartao(true, codigoAutorizacao, null);
    }

    public static AutorizacaoCartao recusada(MotivoRecusa motivoRecusa) {
        return new AutorizacaoCartao(false, null, motivoRecusa);
    }
}
