package br.edu.infnet.ecommerce.pagamento.domain;

public record NumeroCartao(String valor) {

    public NumeroCartao {
        if (valor == null) {
            throw new NumeroCartaoInvalidoException("O número do cartão é obrigatório");
        }
        valor = valor.replaceAll("[\\s.-]", "");
        if (!valor.matches("\\d{4,19}")) {
            throw new NumeroCartaoInvalidoException(
                    "O número do cartão deve conter apenas dígitos, entre 4 e 19 posições"
            );
        }
    }

    public String ultimosQuatroDigitos() {
        return valor.substring(valor.length() - 4);
    }

    public boolean terminaEm(String sufixo) {
        return valor.endsWith(sufixo);
    }

    public String mascarado() {
        return "**** **** **** " + ultimosQuatroDigitos();
    }

    /** Evita que o número completo escape em logs ou mensagens de erro. */
    @Override
    public String toString() {
        return mascarado();
    }
}
