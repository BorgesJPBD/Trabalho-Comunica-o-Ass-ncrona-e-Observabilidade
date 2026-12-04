package br.edu.mensageria.consumidor;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String FILA_TAREFAS = "tarefas";

    /** Declara a mesma fila durável (não tem problema declarar nos dois lados). */
    @Bean
    public Queue filaTarefas() {
        return QueueBuilder.durable(FILA_TAREFAS).build();
    }

    /** Converte o JSON recebido para o tipo do parâmetro do listener (Tarefa). */
    @Bean
    public MessageConverter conversorJson(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter conversor = new Jackson2JsonMessageConverter(objectMapper);
        conversor.setAlwaysConvertToInferredType(true);
        return conversor;
    }
}
