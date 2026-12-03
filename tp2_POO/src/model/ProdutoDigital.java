package model;

import exception.EstoqueInsuficienteException;
import java.util.Locale;


//Representa um produto digital com tamanho de arquivo, link para download e estoque ilimitado (sem cobrança de frete).

public class ProdutoDigital extends Produto {
    private double tamArquivoMB;
    private String link;

    public ProdutoDigital() {
        super();
        this.tamArquivoMB = 0;
        this.link = "Sem link";
    }

    public ProdutoDigital(String nome, double preco, int codigo, String descricao, String categoria, double tamArquivoMB, String link) {
        super(nome, preco, codigo, descricao, categoria, 999999);
        setTamArquivoMB(tamArquivoMB);
        setLink(link);
    }

    public double getTamArquivoMB() {
        return tamArquivoMB;
    }

    public void setTamArquivoMB(double tamArquivoMB) {
        if (tamArquivoMB < 0) {
            throw new IllegalArgumentException("Tamanho do arquivo não pode ser negativo.");
        }
        this.tamArquivoMB = tamArquivoMB;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        if (link == null || link.trim().isEmpty()) {
            throw new IllegalArgumentException("Link para download não pode ser vazio.");
        }
        this.link = link.trim();
    }

    @Override
    public double calcularFrete(double totalPedido) {
        return 0.0;
    }

    @Override
    public String getTipoProduto() {
        return "Digital";
    }

    @Override
    public boolean temEstoqueDisponivel(int quantidade) {
        // Produto digital possui estoque ilimitado
        return quantidade > 0;
    }

    @Override
    public void baixarEstoque(int quantidade) throws EstoqueInsuficienteException {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade para baixa deve ser maior que zero.");
        }
        // Estoque ilimitado: não decrementa
    }

    @Override
    public void reporEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade para reposição deve ser maior que zero.");
        }
        // Estoque ilimitado: não precisa repor
    }

    @Override
    public String getDetalhesEspecificos() {
        return String.format(Locale.forLanguageTag("pt-BR"),
                "Arquivo: %.1f MB | Download: %s | Estoque: Ilimitado", this.tamArquivoMB, this.link);
    }
}
