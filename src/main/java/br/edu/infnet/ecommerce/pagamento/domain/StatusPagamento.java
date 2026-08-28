package br.edu.infnet.ecommerce.pagamento.domain;

public enum StatusPagamento {

    CRIADO,
    APROVADO,
    RECUSADO;

    public boolean finalizado() {
        return this != CRIADO;
    }
}
