package br.edu.infnet.ecommerce.pagamento.domain;

public class PagamentoJaProcessadoException extends IllegalStateException {

    public PagamentoJaProcessadoException(String message) {
        super(message);
    }
}
