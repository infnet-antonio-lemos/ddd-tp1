package br.edu.infnet.ecommerce.integracao.pedido;

import br.edu.infnet.ecommerce.entity.Pedido;
import br.edu.infnet.ecommerce.pagamento.domain.Dinheiro;
import br.edu.infnet.ecommerce.pagamento.domain.PedidoId;
import br.edu.infnet.ecommerce.pagamento.domain.UsuarioId;
import br.edu.infnet.ecommerce.pagamento.domain.integracao.PedidoGateway;
import br.edu.infnet.ecommerce.pagamento.domain.integracao.ResultadoPagamentoNotificado;
import br.edu.infnet.ecommerce.pagamento.domain.integracao.ResumoPedido;
import br.edu.infnet.ecommerce.repository.PedidoRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class PedidoGatewayMonolito implements PedidoGateway {

    private static final String STATUS_AGUARDANDO_PAGAMENTO = "AGUARDANDO_PAGAMENTO";
    private static final String STATUS_PAGO = "PAGO";
    private static final String STATUS_PAGAMENTO_RECUSADO = "PAGAMENTO_RECUSADO";

    private final PedidoRepository pedidoRepository;

    public PedidoGatewayMonolito(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    /**
     * Traduz o modelo rico de Pedido para o resumo mínimo que o Pagamento pede.
     * Itens, produtos e dados cadastrais do usuário não atravessam a fronteira.
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<ResumoPedido> consultarPedido(PedidoId pedidoId) {
        return pedidoRepository.findById(pedidoId.valor())
                .map(pedido -> new ResumoPedido(
                        PedidoId.de(pedido.getId()),
                        UsuarioId.de(pedido.getUsuario().getId()),
                        Dinheiro.de(pedido.getValorTotal()),
                        STATUS_AGUARDANDO_PAGAMENTO.equals(pedido.getStatus())
                ));
    }

    /**
     * Reação do contexto de Pedido ao desfecho do pagamento.
     *
     * Hoje é uma chamada síncrona de método; depois da extração, passa a ser o
     * tratamento do evento PagamentoAprovado / PagamentoRecusado.
     */
    @Override
    @Transactional
    public void notificarResultado(ResultadoPagamentoNotificado resultado) {
        Pedido pedido = pedidoRepository.findById(resultado.pedidoId().valor())
                .orElse(null);

        if (pedido == null) {
            return;
        }

        pedido.setStatus(resultado.aprovado()
                ? STATUS_PAGO
                : STATUS_PAGAMENTO_RECUSADO);

        pedidoRepository.save(pedido);
    }
}
