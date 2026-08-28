package br.edu.infnet.ecommerce.pagamento.application;

import br.edu.infnet.ecommerce.pagamento.domain.Dinheiro;
import br.edu.infnet.ecommerce.pagamento.domain.FormaPagamento;
import br.edu.infnet.ecommerce.pagamento.domain.NumeroCartao;
import br.edu.infnet.ecommerce.pagamento.domain.Pagamento;
import br.edu.infnet.ecommerce.pagamento.domain.PagamentoId;
import br.edu.infnet.ecommerce.pagamento.domain.PagamentoNaoEncontradoException;
import br.edu.infnet.ecommerce.pagamento.domain.PagamentoRepository;
import br.edu.infnet.ecommerce.pagamento.domain.PedidoId;
import br.edu.infnet.ecommerce.pagamento.domain.ProcessadorCartao;
import br.edu.infnet.ecommerce.pagamento.domain.integracao.PedidoGateway;
import br.edu.infnet.ecommerce.pagamento.domain.integracao.ResultadoPagamentoNotificado;
import br.edu.infnet.ecommerce.pagamento.domain.integracao.ResumoPedido;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PagamentoApplicationService {

    private final PagamentoRepository pagamentoRepository;
    private final ProcessadorCartao processadorCartao;
    private final PedidoGateway pedidoGateway;

    public PagamentoApplicationService(
            PagamentoRepository pagamentoRepository,
            ProcessadorCartao processadorCartao,
            PedidoGateway pedidoGateway
    ) {
        this.pagamentoRepository = pagamentoRepository;
        this.processadorCartao = processadorCartao;
        this.pedidoGateway = pedidoGateway;
    }

    @Transactional
    public PagamentoResumo processar(SolicitarPagamentoCommand comando) {
        PedidoId pedidoId = PedidoId.de(comando.pedidoId());

        // 1. Fronteira de integração: o único contato com o mundo de Pedido.
        ResumoPedido resumoPedido = pedidoGateway.consultarPedido(pedidoId)
                .orElseThrow(() -> new PedidoIndisponivelException(
                        "Pedido não disponível para pagamento: " + comando.pedidoId()
                ));

        // 2. Idempotência: um pedido tem no máximo um pagamento.
        if (pagamentoRepository.porPedido(pedidoId).isPresent()) {
            throw new PedidoIndisponivelException(
                    "O pedido " + comando.pedidoId() + " já possui um pagamento registrado"
            );
        }

        // 3. Monta o agregado. O valor vem da fonte da verdade, não do cliente.
        Pagamento pagamento = Pagamento.solicitar(
                resumoPedido.pedidoId(),
                resumoPedido.usuarioId(),
                Dinheiro.de(resumoPedido.valorTotal().valor()),
                FormaPagamento.de(comando.formaPagamento()),
                new NumeroCartao(comando.numeroCartao())
        );

        // 4. As regras rodam DENTRO do agregado.
        pagamento.processar(processadorCartao);

        Pagamento pagamentoSalvo = pagamentoRepository.salvar(pagamento);

        // 5. Devolve o desfecho ao contexto de Pedido pela interface de integração.
        pedidoGateway.notificarResultado(new ResultadoPagamentoNotificado(
                pagamentoSalvo.pedidoId(),
                pagamentoSalvo.id(),
                pagamentoSalvo.aprovado(),
                pagamentoSalvo.descricaoDaRecusa()
        ));

        return PagamentoResumo.de(pagamentoSalvo);
    }

    @Transactional(readOnly = true)
    public PagamentoResumo consultarPorId(String pagamentoId) {
        return pagamentoRepository.porId(PagamentoId.de(pagamentoId))
                .map(PagamentoResumo::de)
                .orElseThrow(() -> new PagamentoNaoEncontradoException(
                        "Pagamento não encontrado: " + pagamentoId
                ));
    }

    @Transactional(readOnly = true)
    public PagamentoResumo consultarPorPedido(Long pedidoId) {
        return pagamentoRepository.porPedido(PedidoId.de(pedidoId))
                .map(PagamentoResumo::de)
                .orElseThrow(() -> new PagamentoNaoEncontradoException(
                        "Nenhum pagamento encontrado para o pedido: " + pedidoId
                ));
    }

    @Transactional(readOnly = true)
    public List<PagamentoResumo> listar() {
        return pagamentoRepository.todos().stream()
                .map(PagamentoResumo::de)
                .toList();
    }
}
