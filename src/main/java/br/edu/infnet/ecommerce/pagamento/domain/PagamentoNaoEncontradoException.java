package br.edu.infnet.ecommerce.pagamento.domain;

public class PagamentoNaoEncontradoException extends RuntimeException {

    public PagamentoNaoEncontradoException(String message) {
        super(message);
    }
}
