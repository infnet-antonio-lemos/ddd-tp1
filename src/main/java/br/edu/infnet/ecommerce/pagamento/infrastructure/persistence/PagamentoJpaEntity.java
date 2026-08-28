package br.edu.infnet.ecommerce.pagamento.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidade JPA — detalhe de infraestrutura, separada do agregado.
 */
@Entity
@Table(name = "pagamentos")
public class PagamentoJpaEntity {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "pedido_id", nullable = false, unique = true)
    private Long pedidoId;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_pagamento", nullable = false, length = 20)
    private FormaPagamentoJpa formaPagamento;

    @Column(name = "cartao_mascarado", length = 25)
    private String cartaoMascarado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusPagamentoJpa status;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo_recusa", length = 40)
    private MotivoRecusaJpa motivoRecusa;

    @Column(name = "codigo_autorizacao", length = 40)
    private String codigoAutorizacao;

    @Column(name = "solicitado_em", nullable = false)
    private LocalDateTime solicitadoEm;

    @Column(name = "processado_em")
    private LocalDateTime processadoEm;

    protected PagamentoJpaEntity() {
    }

    PagamentoJpaEntity(
            String id,
            Long pedidoId,
            Long usuarioId,
            BigDecimal valor,
            FormaPagamentoJpa formaPagamento,
            String cartaoMascarado,
            StatusPagamentoJpa status,
            MotivoRecusaJpa motivoRecusa,
            String codigoAutorizacao,
            LocalDateTime solicitadoEm,
            LocalDateTime processadoEm
    ) {
        this.id = id;
        this.pedidoId = pedidoId;
        this.usuarioId = usuarioId;
        this.valor = valor;
        this.formaPagamento = formaPagamento;
        this.cartaoMascarado = cartaoMascarado;
        this.status = status;
        this.motivoRecusa = motivoRecusa;
        this.codigoAutorizacao = codigoAutorizacao;
        this.solicitadoEm = solicitadoEm;
        this.processadoEm = processadoEm;
    }

    String getId() {
        return id;
    }

    Long getPedidoId() {
        return pedidoId;
    }

    Long getUsuarioId() {
        return usuarioId;
    }

    BigDecimal getValor() {
        return valor;
    }

    FormaPagamentoJpa getFormaPagamento() {
        return formaPagamento;
    }

    String getCartaoMascarado() {
        return cartaoMascarado;
    }

    StatusPagamentoJpa getStatus() {
        return status;
    }

    MotivoRecusaJpa getMotivoRecusa() {
        return motivoRecusa;
    }

    String getCodigoAutorizacao() {
        return codigoAutorizacao;
    }

    LocalDateTime getSolicitadoEm() {
        return solicitadoEm;
    }

    LocalDateTime getProcessadoEm() {
        return processadoEm;
    }
}
