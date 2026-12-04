package br.edu.mensageria.modelo;

import java.math.BigDecimal;

/**
 * Mensagem trafegada pela fila "tarefas" (enviada como JSON).
 * Cada tarefa é um pedido da loja de informática que precisa ser processado:
 * conferir estoque, separar o produto e confirmar o pedido.
 */
public record Tarefa(
        long id,
        String descricao,
        String produto,
        String categoria,
        int quantidade,
        BigDecimal precoUnitario,
        BigDecimal valorTotal,
        String cliente,
        String criadaEm) {
}
