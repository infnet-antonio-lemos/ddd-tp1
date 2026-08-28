package br.edu.infnet.ecommerce.pagamento.domain;

public class NumeroCartaoInvalidoException extends IllegalArgumentException {

    public NumeroCartaoInvalidoException(String message) {
        super(message);
    }
}
