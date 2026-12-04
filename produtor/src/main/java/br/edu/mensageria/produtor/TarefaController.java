package br.edu.mensageria.produtor;

import br.edu.mensageria.modelo.Tarefa;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/tarefas")
public class TarefaController {

    private static final Logger log = LoggerFactory.getLogger(TarefaController.class);

    private final RabbitTemplate rabbitTemplate;
    private final Counter contadorEnviadas;
    private final AtomicLong sequencia = new AtomicLong();

    public TarefaController(RabbitTemplate rabbitTemplate, MeterRegistry registry) {
        this.rabbitTemplate = rabbitTemplate;
        // Exposto no Prometheus como: tarefas_enviadas_total
        this.contadorEnviadas = Counter.builder("tarefas.enviadas")
                .description("Total de tarefas enviadas para a fila")
                .register(registry);
    }

    /**
     * Envia N tarefas para a fila.
     * Exemplo: POST http://localhost:8080/tarefas?quantidade=10
     */
    @PostMapping
    public Map<String, Object> enviar(@RequestParam(defaultValue = "10") int quantidade) {
        for (int i = 0; i < quantidade; i++) {
            long id = sequencia.incrementAndGet();
            Tarefa tarefa = new Tarefa(id, "Tarefa #" + id, Instant.now().toString());

            rabbitTemplate.convertAndSend(RabbitConfig.FILA_TAREFAS, tarefa);
            contadorEnviadas.increment();

            log.info("[PRODUTOR] Enviada {} | total enviadas: {}", tarefa.descricao(), sequencia.get());
        }
        return Map.of(
                "enviadasAgora", quantidade,
                "totalEnviadas", sequencia.get());
    }

    /** Resumo: GET http://localhost:8080/tarefas/resumo */
    @GetMapping("/resumo")
    public Map<String, Object> resumo() {
        return Map.of("totalEnviadas", sequencia.get());
    }
}
