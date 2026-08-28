package br.edu.infnet.ecommerce.pagamento.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface PagamentoSpringDataRepository extends JpaRepository<PagamentoJpaEntity, String> {

    Optional<PagamentoJpaEntity> findByPedidoId(Long pedidoId);
}
