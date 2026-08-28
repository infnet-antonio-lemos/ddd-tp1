package br.edu.infnet.ecommerce.pagamento.infrastructure.persistence;

enum MotivoRecusaJpa {
    VALOR_INVALIDO,
    FORMA_PAGAMENTO_NAO_SUPORTADA,
    CARTAO_INVALIDO,
    LIMITE_EXCEDIDO,
    CARTAO_BLOQUEADO
}
