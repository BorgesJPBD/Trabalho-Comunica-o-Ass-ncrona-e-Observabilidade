package br.edu.mensageria.consumidor;

import br.edu.mensageria.modelo.Tarefa;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class ProcessadorTarefas {

    private static final Logger log = LoggerFactory.getLogger(ProcessadorTarefas.class);

    private final MeterRegistry registry;
    private final Counter contadorProcessadas;
    private final Timer tempoProcessamento;
    private final AtomicLong totalProcessadas = new AtomicLong();

    private final int minimoMs;
    private final int maximoMs;

    public ProcessadorTarefas(MeterRegistry registry,
                              @Value("${tarefas.processamento.minimo-ms}") int minimoMs,
                              @Value("${tarefas.processamento.maximo-ms}") int maximoMs) {
        this.registry = registry;
        this.minimoMs = minimoMs;
        this.maximoMs = maximoMs;

        // Prometheus: tarefas_processadas_total
        this.contadorProcessadas = Counter.builder("tarefas.processadas")
                .description("Total de tarefas processadas pelo consumidor")
                .register(registry);

        // Prometheus: tarefas_processamento_seconds_count / _sum / _max / _bucket
        this.tempoProcessamento = Timer.builder("tarefas.processamento")
                .description("Tempo gasto para processar cada tarefa")
                .publishPercentileHistogram()
                .register(registry);
    }

    @RabbitListener(queues = RabbitConfig.FILA_TAREFAS)
    public void processar(Tarefa tarefa,
                          @Header(name = AmqpHeaders.REDELIVERED, required = false) Boolean reentregue)
            throws InterruptedException {

        String aviso = Boolean.TRUE.equals(reentregue) ? " (REENTREGUE: não foi concluída antes da interrupção)" : "";
        log.info("[CONSUMIDOR] Recebida {}{}", tarefa.descricao(), aviso);

        Timer.Sample cronometro = Timer.start(registry);

        // Simula um trabalho demorado
        Thread.sleep(ThreadLocalRandom.current().nextInt(minimoMs, maximoMs + 1));

        long duracaoNs = cronometro.stop(tempoProcessamento);
        contadorProcessadas.increment();
        long total = totalProcessadas.incrementAndGet();

        log.info("[CONSUMIDOR] Concluída {} em {} ms | processadas nesta execução: {}",
                tarefa.descricao(), duracaoNs / 1_000_000, total);
    }
}
