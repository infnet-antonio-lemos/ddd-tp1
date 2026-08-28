package br.edu.infnet.ecommerce.integracao.pagamento;

import br.edu.infnet.ecommerce.pagamento.application.PagamentoApplicationService;
import br.edu.infnet.ecommerce.pagamento.application.PagamentoResumo;
import br.edu.infnet.ecommerce.pagamento.application.SolicitarPagamentoCommand;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "ecommerce.pagamento.modo",
        havingValue = "local",
        matchIfMissing = true
)
public class GatewayPagamentoLocal implements GatewayPagamento {

    private final PagamentoApplicationService pagamentoApplicationService;

    public GatewayPagamentoLocal(PagamentoApplicationService pagamentoApplicationService) {
        this.pagamentoApplicationService = pagamentoApplicationService;
    }

    @Override
    public ResultadoPagamento cobrar(SolicitacaoPagamento solicitacao) {
        PagamentoResumo resumo = pagamentoApplicationService.processar(
                new SolicitarPagamentoCommand(
                        solicitacao.pedidoId(),
                        solicitacao.formaPagamento(),
                        solicitacao.numeroCartao()
                )
        );

        return new ResultadoPagamento(
                resumo.aprovado(),
                resumo.pagamentoId(),
                resumo.status(),
                resumo.descricaoRecusa(),
                resumo.codigoAutorizacao()
        );
    }
}
