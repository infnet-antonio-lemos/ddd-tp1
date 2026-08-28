package br.edu.infnet.ecommerce.integracao.pagamento;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;

@Component
@ConditionalOnProperty(name = "ecommerce.pagamento.modo", havingValue = "remoto")
public class GatewayPagamentoHttp implements GatewayPagamento {

    private final RestClient restClient;

    public GatewayPagamentoHttp(
            RestClient.Builder restClientBuilder,
            @Value("${ecommerce.pagamento.url:http://localhost:8081}") String urlBase
    ) {
        this.restClient = restClientBuilder.baseUrl(urlBase).build();
    }

    @Override
    public ResultadoPagamento cobrar(SolicitacaoPagamento solicitacao) {
        try {
            RespostaPagamento resposta = restClient.post()
                    .uri("/pagamentos")
                    .body(solicitacao)
                    .retrieve()
                    .body(RespostaPagamento.class);

            if (resposta == null) {
                return indisponivel("Resposta vazia do serviço de pagamento");
            }

            return new ResultadoPagamento(
                    "APROVADO".equals(resposta.status()),
                    resposta.pagamentoId(),
                    resposta.status(),
                    resposta.descricaoRecusa(),
                    resposta.codigoAutorizacao()
            );
        } catch (RuntimeException excecao) {
            return indisponivel("Serviço de pagamento indisponível: " + excecao.getMessage());
        }
    }

    private ResultadoPagamento indisponivel(String motivo) {
        return new ResultadoPagamento(false, null, "RECUSADO", motivo, null);
    }

    /** Espelho do contrato publicado pelo serviço de Pagamento. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    record RespostaPagamento(
            String pagamentoId,
            Long pedidoId,
            String status,
            String descricaoRecusa,
            String codigoAutorizacao,
            LocalDateTime processadoEm
    ) {
    }
}
