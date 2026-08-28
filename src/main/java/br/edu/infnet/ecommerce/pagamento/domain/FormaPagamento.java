package br.edu.infnet.ecommerce.pagamento.domain;

public enum FormaPagamento {

    CARTAO(true),
    BOLETO(false),
    PIX(false);

    private final boolean suportada;

    FormaPagamento(boolean suportada) {
        this.suportada = suportada;
    }

    public boolean suportada() {
        return suportada;
    }

    public static FormaPagamento de(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("A forma de pagamento é obrigatória");
        }
        try {
            return FormaPagamento.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException excecao) {
            throw new IllegalArgumentException("Forma de pagamento desconhecida: " + valor);
        }
    }
}
