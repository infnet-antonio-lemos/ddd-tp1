package br.edu.infnet.ecommerce.pagamento.infrastructure.gateway;

import br.edu.infnet.ecommerce.pagamento.domain.AutorizacaoCartao;
import br.edu.infnet.ecommerce.pagamento.domain.MotivoRecusa;
import br.edu.infnet.ecommerce.pagamento.domain.ProcessadorCartao;
import br.edu.infnet.ecommerce.pagamento.domain.RequisicaoAutorizacao;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@ConditionalOnProperty(
        name = "ecommerce.pagamento.processador",
        havingValue = "simulado",
        matchIfMissing = true
)
public class ProcessadorCartaoSimulado implements ProcessadorCartao {

    private static final String SUFIXO_CARTAO_BLOQUEADO = "0000";

    @Override
    public AutorizacaoCartao autorizar(RequisicaoAutorizacao requisicao) {
        if (requisicao.cartao().terminaEm(SUFIXO_CARTAO_BLOQUEADO)) {
            return AutorizacaoCartao.recusada(MotivoRecusa.CARTAO_BLOQUEADO);
        }

        return AutorizacaoCartao.aprovada(gerarCodigoAutorizacao());
    }

    private String gerarCodigoAutorizacao() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
