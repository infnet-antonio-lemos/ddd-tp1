package br.edu.infnet.ecommerce.pagamento.domain;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * AGGREGATE ROOT do contexto de Pagamento.
 */
public class Pagamento {

    /** Regra de negócio: teto por transação. */
    public static final Dinheiro LIMITE_POR_TRANSACAO = Dinheiro.de("10000.00");

    private final PagamentoId id;
    private final PedidoId pedidoId;
    private final UsuarioId usuarioId;
    private final Dinheiro valor;
    private final FormaPagamento formaPagamento;

    /**
     * Número completo do cartão. Fica em memória apenas durante o processamento
     * e é nulo quando o agregado é reconstituído do banco, porque o dado
     * sensível nunca é persistido.
     */
    private final NumeroCartao cartao;

    private final String cartaoMascarado;
    private final LocalDateTime solicitadoEm;

    private StatusPagamento status;
    private MotivoRecusa motivoRecusa;
    private String codigoAutorizacao;
    private LocalDateTime processadoEm;

    private Pagamento(
            PagamentoId id,
            PedidoId pedidoId,
            UsuarioId usuarioId,
            Dinheiro valor,
            FormaPagamento formaPagamento,
            NumeroCartao cartao,
            String cartaoMascarado,
            StatusPagamento status,
            MotivoRecusa motivoRecusa,
            String codigoAutorizacao,
            LocalDateTime solicitadoEm,
            LocalDateTime processadoEm
    ) {
        this.id = Objects.requireNonNull(id, "O identificador do pagamento é obrigatório");
        this.pedidoId = Objects.requireNonNull(pedidoId, "O pedido é obrigatório");
        this.usuarioId = Objects.requireNonNull(usuarioId, "O usuário é obrigatório");
        this.valor = Objects.requireNonNull(valor, "O valor é obrigatório");
        this.formaPagamento = Objects.requireNonNull(formaPagamento, "A forma de pagamento é obrigatória");
        this.cartao = cartao;
        this.cartaoMascarado = cartaoMascarado;
        this.status = status;
        this.motivoRecusa = motivoRecusa;
        this.codigoAutorizacao = codigoAutorizacao;
        this.solicitadoEm = solicitadoEm;
        this.processadoEm = processadoEm;
    }

    /**
     * Fábrica do agregado: um Pagamento nasce sempre consistente e no estado CRIADO.
     */
    public static Pagamento solicitar(
            PedidoId pedidoId,
            UsuarioId usuarioId,
            Dinheiro valor,
            FormaPagamento formaPagamento,
            NumeroCartao cartao
    ) {
        Objects.requireNonNull(cartao, "O cartão é obrigatório");

        return new Pagamento(
                PagamentoId.novo(),
                pedidoId,
                usuarioId,
                valor,
                formaPagamento,
                cartao,
                cartao.mascarado(),
                StatusPagamento.CRIADO,
                null,
                null,
                LocalDateTime.now(),
                null
        );
    }

    /**
     * Reconstitui o agregado a partir da persistência.
     *
     * Usado somente pelo adaptador JPA. O cartão completo não é restaurado,
     * então um pagamento vindo do banco não pode ser reprocessado — o que a
     * guarda de estado em processar() já impede.
     */
    public static Pagamento reconstituir(
            PagamentoId id,
            PedidoId pedidoId,
            UsuarioId usuarioId,
            Dinheiro valor,
            FormaPagamento formaPagamento,
            String cartaoMascarado,
            StatusPagamento status,
            MotivoRecusa motivoRecusa,
            String codigoAutorizacao,
            LocalDateTime solicitadoEm,
            LocalDateTime processadoEm
    ) {
        return new Pagamento(
                id, pedidoId, usuarioId, valor, formaPagamento,
                null, cartaoMascarado, status, motivoRecusa,
                codigoAutorizacao, solicitadoEm, processadoEm
        );
    }

    /**
     * Único ponto de mudança de estado do agregado.
     *
     * Regras preservadas do sistema legado, nesta ordem:
     *   1. valor menor ou igual a zero .......... recusado (VALOR_INVALIDO)
     *   2. forma diferente de cartão ............ recusado (FORMA_PAGAMENTO_NAO_SUPORTADA)
     *   3. valor acima de R$ 10.000,00 .......... recusado (LIMITE_EXCEDIDO)
     *   4. cartão terminado em 0000 ............. recusado (CARTAO_BLOQUEADO), via operadora
     *   5. demais cartões válidos ............... aprovados com código de autorização
     *
     * As regras 1 a 3 são invariantes do próprio negócio e ficam no agregado.
     * A regra 4 depende de um sistema externo e por isso é delegada à porta
     * ProcessadorCartao — o domínio continua sem saber quem é a operadora.
     */
    public void processar(ProcessadorCartao processadorCartao) {
        Objects.requireNonNull(processadorCartao, "O processador de cartão é obrigatório");

        if (status.finalizado()) {
            throw new PagamentoJaProcessadoException(
                    "O pagamento " + id + " já foi processado com o status " + status
            );
        }

        Optional<MotivoRecusa> recusaAntecipada = avaliarRegrasInternas();
        if (recusaAntecipada.isPresent()) {
            recusar(recusaAntecipada.get());
            return;
        }

        AutorizacaoCartao autorizacao = processadorCartao.autorizar(
                new RequisicaoAutorizacao(id, valor, cartao)
        );

        if (autorizacao.aprovada()) {
            aprovar(autorizacao.codigoAutorizacao());
        } else {
            recusar(autorizacao.motivoRecusa());
        }
    }

    private Optional<MotivoRecusa> avaliarRegrasInternas() {
        if (!valor.positivo()) {
            return Optional.of(MotivoRecusa.VALOR_INVALIDO);
        }
        if (!formaPagamento.suportada()) {
            return Optional.of(MotivoRecusa.FORMA_PAGAMENTO_NAO_SUPORTADA);
        }
        if (valor.maiorQue(LIMITE_POR_TRANSACAO)) {
            return Optional.of(MotivoRecusa.LIMITE_EXCEDIDO);
        }
        return Optional.empty();
    }

    private void aprovar(String codigoAutorizacao) {
        this.status = StatusPagamento.APROVADO;
        this.codigoAutorizacao = codigoAutorizacao;
        this.motivoRecusa = null;
        this.processadoEm = LocalDateTime.now();
    }

    private void recusar(MotivoRecusa motivoRecusa) {
        this.status = StatusPagamento.RECUSADO;
        this.motivoRecusa = motivoRecusa;
        this.codigoAutorizacao = null;
        this.processadoEm = LocalDateTime.now();
    }

    public boolean aprovado() {
        return status == StatusPagamento.APROVADO;
    }

    public String descricaoDaRecusa() {
        return motivoRecusa == null ? null : motivoRecusa.descricao();
    }

    public PagamentoId id() {
        return id;
    }

    public PedidoId pedidoId() {
        return pedidoId;
    }

    public UsuarioId usuarioId() {
        return usuarioId;
    }

    public Dinheiro valor() {
        return valor;
    }

    public FormaPagamento formaPagamento() {
        return formaPagamento;
    }

    public String cartaoMascarado() {
        return cartaoMascarado;
    }

    public StatusPagamento status() {
        return status;
    }

    public MotivoRecusa motivoRecusa() {
        return motivoRecusa;
    }

    public String codigoAutorizacao() {
        return codigoAutorizacao;
    }

    public LocalDateTime solicitadoEm() {
        return solicitadoEm;
    }

    public LocalDateTime processadoEm() {
        return processadoEm;
    }

    @Override
    public boolean equals(Object outro) {
        if (this == outro) {
            return true;
        }
        if (!(outro instanceof Pagamento pagamento)) {
            return false;
        }
        return id.equals(pagamento.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
