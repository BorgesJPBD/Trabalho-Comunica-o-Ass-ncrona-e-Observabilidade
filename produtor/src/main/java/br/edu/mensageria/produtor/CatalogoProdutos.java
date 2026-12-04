package br.edu.mensageria.produtor;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Catálogo fictício da loja de informática usado para gerar os pedidos.
 */
public final class CatalogoProdutos {

    public record Produto(String nome, String categoria, BigDecimal preco) {
    }

    private static final List<Produto> PRODUTOS = List.of(
            new Produto("Notebook Lenovo IdeaPad 3 i5 8GB 512GB SSD", "Notebooks", new BigDecimal("3299.00")),
            new Produto("Notebook Dell Inspiron 15 i7 16GB 1TB SSD", "Notebooks", new BigDecimal("5499.00")),
            new Produto("Monitor LG 24\" Full HD IPS", "Monitores", new BigDecimal("749.90")),
            new Produto("Monitor Samsung Odyssey 27\" 165Hz", "Monitores", new BigDecimal("1599.00")),
            new Produto("Placa de Vídeo RTX 4060 8GB", "Hardware", new BigDecimal("2199.00")),
            new Produto("Processador AMD Ryzen 5 5600", "Hardware", new BigDecimal("749.00")),
            new Produto("Memória RAM DDR4 16GB 3200MHz", "Hardware", new BigDecimal("289.90")),
            new Produto("SSD NVMe Kingston 1TB", "Armazenamento", new BigDecimal("429.90")),
            new Produto("HD Externo Seagate 2TB", "Armazenamento", new BigDecimal("459.00")),
            new Produto("Teclado Mecânico Redragon Kumara", "Periféricos", new BigDecimal("219.90")),
            new Produto("Mouse Gamer Logitech G203", "Periféricos", new BigDecimal("149.90")),
            new Produto("Headset HyperX Cloud Stinger", "Periféricos", new BigDecimal("279.00")),
            new Produto("Webcam Logitech C920 Full HD", "Periféricos", new BigDecimal("399.00")),
            new Produto("Roteador TP-Link Archer AX23 Wi-Fi 6", "Redes", new BigDecimal("399.90")),
            new Produto("Impressora Epson EcoTank L3250", "Impressoras", new BigDecimal("1099.00")),
            new Produto("Cadeira Gamer ThunderX3", "Acessórios", new BigDecimal("1299.00"))
    );

    private static final List<String> CLIENTES = List.of(
            "Ana Souza", "Bruno Lima", "Carla Mendes", "Diego Rocha", "Eduarda Alves",
            "Felipe Costa", "Gabriela Nunes", "Henrique Dias", "Isabela Martins", "Lucas Pereira"
    );

    private CatalogoProdutos() {
    }

    public static Produto produtoAleatorio() {
        return PRODUTOS.get(ThreadLocalRandom.current().nextInt(PRODUTOS.size()));
    }

    public static String clienteAleatorio() {
        return CLIENTES.get(ThreadLocalRandom.current().nextInt(CLIENTES.size()));
    }

    /** Quantidade entre 1 e 3 unidades. */
    public static int quantidadeAleatoria() {
        return ThreadLocalRandom.current().nextInt(1, 4);
    }
}
