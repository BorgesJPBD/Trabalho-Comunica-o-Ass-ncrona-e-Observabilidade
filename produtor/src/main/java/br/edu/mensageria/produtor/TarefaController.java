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

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/tarefas")
public class TarefaController {

    private static final Logger log = LoggerFactory.getLogger(TarefaController.class);
    private static final NumberFormat REAL = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private final RabbitTemplate rabbitTemplate;
    private final Counter contadorEnviadas;
    private final AtomicLong sequencia = new AtomicLong();

    public TarefaController(RabbitTemplate rabbitTemplate, MeterRegistry registry) {
        this.rabbitTemplate = rabbitTemplate;
        // Exposto no Prometheus como: tarefas_enviadas_total
        this.contadorEnviadas = Counter.builder("tarefas.enviadas")
                .description("Total de tarefas (pedidos) enviadas para a fila")
                .register(registry);
    }

    /**
     * Gera N pedidos da loja de informática e envia cada um como uma tarefa na fila.
     * Exemplo: POST http://localhost:8080/tarefas?quantidade=10
     */
    @PostMapping
    public Map<String, Object> enviar(@RequestParam(defaultValue = "10") int quantidade) {
        List<Tarefa> enviadas = new ArrayList<>();

        for (int i = 0; i < quantidade; i++) {
            long id = sequencia.incrementAndGet();
            CatalogoProdutos.Produto produto = CatalogoProdutos.produtoAleatorio();
            int qtd = CatalogoProdutos.quantidadeAleatoria();
            BigDecimal total = produto.preco().multiply(BigDecimal.valueOf(qtd));

            Tarefa tarefa = new Tarefa(
                    id,
                    "Processar pedido #" + id,
                    produto.nome(),
                    produto.categoria(),
                    qtd,
                    produto.preco(),
                    total,
                    CatalogoProdutos.clienteAleatorio(),
                    Instant.now().toString());

            rabbitTemplate.convertAndSend(RabbitConfig.FILA_TAREFAS, tarefa);
            contadorEnviadas.increment();
            enviadas.add(tarefa);

            log.info("[PRODUTOR] Pedido #{} enviado | {}x {} | {} | cliente: {} | total enviadas: {}",
                    id, qtd, produto.nome(), REAL.format(total), tarefa.cliente(), sequencia.get());
        }

        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("enviadasAgora", quantidade);
        resposta.put("totalEnviadas", sequencia.get());
        resposta.put("pedidos", enviadas);
        return resposta;
    }

    /** Resumo: GET http://localhost:8080/tarefas/resumo */
    @GetMapping("/resumo")
    public Map<String, Object> resumo() {
        return Map.of("totalEnviadas", sequencia.get());
    }
}
