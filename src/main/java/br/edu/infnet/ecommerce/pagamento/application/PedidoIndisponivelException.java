package br.edu.infnet.ecommerce.pagamento.application;

public class PedidoIndisponivelException extends RuntimeException {

    public PedidoIndisponivelException(String message) {
        super(message);
    }
}
