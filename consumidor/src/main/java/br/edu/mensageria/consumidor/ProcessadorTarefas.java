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

import java.text.NumberFormat;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class ProcessadorTarefas {

    private static final Logger log = LoggerFactory.getLogger(ProcessadorTarefas.class);
    private static final NumberFormat REAL = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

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
                .description("Total de tarefas (pedidos) processadas pelo consumidor")
                .register(registry);

        // Prometheus: tarefas_processamento_seconds_count / _sum / _max / _bucket
        this.tempoProcessamento = Timer.builder("tarefas.processamento")
                .description("Tempo gasto para processar cada pedido")
                .publishPercentileHistogram()
                .register(registry);
    }

    @RabbitListener(queues = RabbitConfig.FILA_TAREFAS)
    public void processar(Tarefa pedido,
                          @Header(name = AmqpHeaders.REDELIVERED, required = false) Boolean reentregue)
            throws InterruptedException {

        String aviso = Boolean.TRUE.equals(reentregue) ? " (REENTREGUE: não foi concluído antes da interrupção)" : "";
        log.info("[CONSUMIDOR] Recebido pedido #{}{} | {}x {} ({}) | {} | cliente: {}",
                pedido.id(), aviso, pedido.quantidade(), pedido.produto(), pedido.categoria(),
                REAL.format(pedido.valorTotal()), pedido.cliente());

        Timer.Sample cronometro = Timer.start(registry);

        // Simula as etapas de um pedido real (o tempo total fica entre minimo-ms e maximo-ms)
        int tempoTotal = ThreadLocalRandom.current().nextInt(minimoMs, maximoMs + 1);
        int etapa = tempoTotal / 3;

        log.info("[CONSUMIDOR]   pedido #{} -> conferindo estoque...", pedido.id());
        Thread.sleep(etapa);
        log.info("[CONSUMIDOR]   pedido #{} -> separando {} unidade(s) no depósito...", pedido.id(), pedido.quantidade());
        Thread.sleep(etapa);
        log.info("[CONSUMIDOR]   pedido #{} -> emitindo nota fiscal...", pedido.id());
        Thread.sleep(tempoTotal - 2L * etapa);

        long duracaoNs = cronometro.stop(tempoProcessamento);
        contadorProcessadas.increment();
        long total = totalProcessadas.incrementAndGet();

        log.info("[CONSUMIDOR] Pedido #{} CONFIRMADO em {} ms | processados nesta execução: {}",
                pedido.id(), duracaoNs / 1_000_000, total);
    }
}
