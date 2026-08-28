package br.edu.infnet.ecommerce.pagamento.infrastructure.persistence;

import br.edu.infnet.ecommerce.pagamento.domain.Dinheiro;
import br.edu.infnet.ecommerce.pagamento.domain.FormaPagamento;
import br.edu.infnet.ecommerce.pagamento.domain.MotivoRecusa;
import br.edu.infnet.ecommerce.pagamento.domain.Pagamento;
import br.edu.infnet.ecommerce.pagamento.domain.PagamentoId;
import br.edu.infnet.ecommerce.pagamento.domain.PedidoId;
import br.edu.infnet.ecommerce.pagamento.domain.StatusPagamento;
import br.edu.infnet.ecommerce.pagamento.domain.UsuarioId;

final class PagamentoJpaMapper {

    private PagamentoJpaMapper() {
    }

    static PagamentoJpaEntity paraEntidade(Pagamento pagamento) {
        return new PagamentoJpaEntity(
                pagamento.id().valor(),
                pagamento.pedidoId().valor(),
                pagamento.usuarioId().valor(),
                pagamento.valor().valor(),
                FormaPagamentoJpa.valueOf(pagamento.formaPagamento().name()),
                pagamento.cartaoMascarado(),
                StatusPagamentoJpa.valueOf(pagamento.status().name()),
                pagamento.motivoRecusa() == null
                        ? null
                        : MotivoRecusaJpa.valueOf(pagamento.motivoRecusa().name()),
                pagamento.codigoAutorizacao(),
                pagamento.solicitadoEm(),
                pagamento.processadoEm()
        );
    }

    static Pagamento paraDominio(PagamentoJpaEntity entidade) {
        return Pagamento.reconstituir(
                PagamentoId.de(entidade.getId()),
                PedidoId.de(entidade.getPedidoId()),
                UsuarioId.de(entidade.getUsuarioId()),
                Dinheiro.de(entidade.getValor()),
                FormaPagamento.valueOf(entidade.getFormaPagamento().name()),
                entidade.getCartaoMascarado(),
                StatusPagamento.valueOf(entidade.getStatus().name()),
                entidade.getMotivoRecusa() == null
                        ? null
                        : MotivoRecusa.valueOf(entidade.getMotivoRecusa().name()),
                entidade.getCodigoAutorizacao(),
                entidade.getSolicitadoEm(),
                entidade.getProcessadoEm()
        );
    }
}
