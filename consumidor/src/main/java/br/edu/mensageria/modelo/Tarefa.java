package br.edu.mensageria.modelo;

/**
 * Mensagem trafegada pela fila "tarefas" (enviada como JSON).
 */
public record Tarefa(long id, String descricao, String criadaEm) {
}
