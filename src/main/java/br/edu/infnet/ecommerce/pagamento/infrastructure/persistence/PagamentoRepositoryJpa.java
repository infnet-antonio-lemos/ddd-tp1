package br.edu.infnet.ecommerce.pagamento.infrastructure.persistence;

import br.edu.infnet.ecommerce.pagamento.domain.Pagamento;
import br.edu.infnet.ecommerce.pagamento.domain.PagamentoId;
import br.edu.infnet.ecommerce.pagamento.domain.PagamentoRepository;
import br.edu.infnet.ecommerce.pagamento.domain.PedidoId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class PagamentoRepositoryJpa implements PagamentoRepository {

    private final PagamentoSpringDataRepository springDataRepository;

    PagamentoRepositoryJpa(PagamentoSpringDataRepository springDataRepository) {
        this.springDataRepository = springDataRepository;
    }

    @Override
    public Pagamento salvar(Pagamento pagamento) {
        PagamentoJpaEntity entidadeSalva =
                springDataRepository.save(PagamentoJpaMapper.paraEntidade(pagamento));
        return PagamentoJpaMapper.paraDominio(entidadeSalva);
    }

    @Override
    public Optional<Pagamento> porId(PagamentoId pagamentoId) {
        return springDataRepository.findById(pagamentoId.valor())
                .map(PagamentoJpaMapper::paraDominio);
    }

    @Override
    public Optional<Pagamento> porPedido(PedidoId pedidoId) {
        return springDataRepository.findByPedidoId(pedidoId.valor())
                .map(PagamentoJpaMapper::paraDominio);
    }

    @Override
    public List<Pagamento> todos() {
        return springDataRepository.findAll().stream()
                .map(PagamentoJpaMapper::paraDominio)
                .toList();
    }
}
