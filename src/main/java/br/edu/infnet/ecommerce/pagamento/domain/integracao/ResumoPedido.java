package br.edu.infnet.ecommerce.pagamento.domain.integracao;

import br.edu.infnet.ecommerce.pagamento.domain.Dinheiro;
import br.edu.infnet.ecommerce.pagamento.domain.PedidoId;
import br.edu.infnet.ecommerce.pagamento.domain.UsuarioId;

public record ResumoPedido(
        PedidoId pedidoId,
        UsuarioId usuarioId,
        Dinheiro valorTotal,
        boolean aguardandoPagamento
) {
}
