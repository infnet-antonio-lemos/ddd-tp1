package br.edu.infnet.ecommerce.pagamento.domain.integracao;

import br.edu.infnet.ecommerce.pagamento.domain.PagamentoId;
import br.edu.infnet.ecommerce.pagamento.domain.PedidoId;

public record ResultadoPagamentoNotificado(
        PedidoId pedidoId,
        PagamentoId pagamentoId,
        boolean aprovado,
        String motivo
) {
}
