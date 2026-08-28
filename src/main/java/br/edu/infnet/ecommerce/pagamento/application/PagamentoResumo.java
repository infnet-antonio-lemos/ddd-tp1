package br.edu.infnet.ecommerce.pagamento.application;

import br.edu.infnet.ecommerce.pagamento.domain.Pagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagamentoResumo(
        String pagamentoId,
        Long pedidoId,
        Long usuarioId,
        BigDecimal valor,
        String formaPagamento,
        String cartaoMascarado,
        String status,
        String motivoRecusa,
        String descricaoRecusa,
        String codigoAutorizacao,
        LocalDateTime processadoEm
) {

    public static PagamentoResumo de(Pagamento pagamento) {
        return new PagamentoResumo(
                pagamento.id().valor(),
                pagamento.pedidoId().valor(),
                pagamento.usuarioId().valor(),
                pagamento.valor().valor(),
                pagamento.formaPagamento().name(),
                pagamento.cartaoMascarado(),
                pagamento.status().name(),
                pagamento.motivoRecusa() == null ? null : pagamento.motivoRecusa().name(),
                pagamento.descricaoDaRecusa(),
                pagamento.codigoAutorizacao(),
                pagamento.processadoEm()
        );
    }

    public boolean aprovado() {
        return "APROVADO".equals(status);
    }
}
