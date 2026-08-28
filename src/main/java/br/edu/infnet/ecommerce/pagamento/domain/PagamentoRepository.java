package br.edu.infnet.ecommerce.pagamento.domain;

import java.util.List;
import java.util.Optional;

public interface PagamentoRepository {

    Pagamento salvar(Pagamento pagamento);

    Optional<Pagamento> porId(PagamentoId pagamentoId);

    Optional<Pagamento> porPedido(PedidoId pedidoId);

    List<Pagamento> todos();
}
