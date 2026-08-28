package br.edu.infnet.ecommerce.pagamento.domain.integracao;

import br.edu.infnet.ecommerce.pagamento.domain.PedidoId;

import java.util.Optional;

public interface PedidoGateway {

    /**
     * Consulta o resumo do pedido a ser cobrado.
     *
     * O valor cobrado é sempre o que a fonte da verdade (o contexto de Pedido)
     * informa, e nunca um valor enviado pelo cliente da API.
     */
    Optional<ResumoPedido> consultarPedido(PedidoId pedidoId);

    /**
     * Comunica o desfecho do pagamento ao contexto de Pedido.
     */
    void notificarResultado(ResultadoPagamentoNotificado resultado);
}
