package br.edu.infnet.ecommerce.pagamento.interfaces.rest;

import br.edu.infnet.ecommerce.pagamento.application.PagamentoApplicationService;
import br.edu.infnet.ecommerce.pagamento.application.PagamentoResumo;
import br.edu.infnet.ecommerce.pagamento.application.SolicitarPagamentoCommand;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pagamentos")
public class PagamentoController {

    private final PagamentoApplicationService pagamentoApplicationService;

    public PagamentoController(PagamentoApplicationService pagamentoApplicationService) {
        this.pagamentoApplicationService = pagamentoApplicationService;
    }

    @GetMapping
    public List<PagamentoResumo> listar() {
        return pagamentoApplicationService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PagamentoResumo processar(@Valid @RequestBody ProcessarPagamentoRequest request) {
        return pagamentoApplicationService.processar(new SolicitarPagamentoCommand(
                request.pedidoId(),
                request.formaPagamento(),
                request.numeroCartao()
        ));
    }

    @GetMapping("/{pagamentoId}")
    public PagamentoResumo buscar(@PathVariable String pagamentoId) {
        return pagamentoApplicationService.consultarPorId(pagamentoId);
    }

    @GetMapping("/pedido/{pedidoId}")
    public PagamentoResumo buscarPorPedido(@PathVariable Long pedidoId) {
        return pagamentoApplicationService.consultarPorPedido(pedidoId);
    }
}
