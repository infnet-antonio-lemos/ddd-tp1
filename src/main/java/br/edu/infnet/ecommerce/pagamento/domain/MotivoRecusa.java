package br.edu.infnet.ecommerce.pagamento.domain;

public enum MotivoRecusa {

    VALOR_INVALIDO("Valor do pagamento deve ser maior que zero"),
    FORMA_PAGAMENTO_NAO_SUPORTADA("Forma de pagamento não suportada"),
    CARTAO_INVALIDO("Número de cartão inválido"),
    LIMITE_EXCEDIDO("Valor acima do limite permitido por transação"),
    CARTAO_BLOQUEADO("Cartão bloqueado pela operadora");

    private final String descricao;

    MotivoRecusa(String descricao) {
        this.descricao = descricao;
    }

    public String descricao() {
        return descricao;
    }
}
