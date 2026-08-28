package br.edu.infnet.ecommerce.pagamento.interfaces.rest;

import br.edu.infnet.ecommerce.pagamento.application.PedidoIndisponivelException;
import br.edu.infnet.ecommerce.pagamento.domain.PagamentoJaProcessadoException;
import br.edu.infnet.ecommerce.pagamento.domain.PagamentoNaoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class PagamentoExceptionHandler {

    @ExceptionHandler(PagamentoNaoEncontradoException.class)
    public ResponseEntity<ErroPagamento> naoEncontrado(PagamentoNaoEncontradoException excecao) {
        return resposta(HttpStatus.NOT_FOUND, excecao.getMessage());
    }

    @ExceptionHandler(PedidoIndisponivelException.class)
    public ResponseEntity<ErroPagamento> pedidoIndisponivel(PedidoIndisponivelException excecao) {
        return resposta(HttpStatus.CONFLICT, excecao.getMessage());
    }

    @ExceptionHandler(PagamentoJaProcessadoException.class)
    public ResponseEntity<ErroPagamento> jaProcessado(PagamentoJaProcessadoException excecao) {
        return resposta(HttpStatus.CONFLICT, excecao.getMessage());
    }

    private ResponseEntity<ErroPagamento> resposta(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(new ErroPagamento(
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                LocalDateTime.now()
        ));
    }
}
