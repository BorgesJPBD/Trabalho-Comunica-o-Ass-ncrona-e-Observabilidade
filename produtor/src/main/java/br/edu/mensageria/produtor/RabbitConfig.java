package br.edu.mensageria.produtor;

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

    /**
     * Fila durável: sobrevive a reinicializações do RabbitMQ.
     * Junto com mensagens persistentes (padrão do Spring AMQP),
     * nada se perde quando o consumidor está desligado.
     */
    @Bean
    public Queue filaTarefas() {
        return QueueBuilder.durable(FILA_TAREFAS).build();
    }

    /** Envia os objetos Java como JSON. */
    @Bean
    public MessageConverter conversorJson(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
