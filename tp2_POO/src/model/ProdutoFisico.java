package model;

import java.util.Locale;


//Representa um produto físico com peso e controle de estoque limitado.

public class ProdutoFisico extends Produto {
    private double peso;

    public ProdutoFisico() {
        super();
        this.peso = 0;
    }

    public ProdutoFisico(String nome, double preco, int codigo, String descricao, String categoria, int estoque, double peso) {
        super(nome, preco, codigo, descricao, categoria, estoque);
        setPeso(peso);
    }

    @Override
    public double calcularFrete(double totalPedido) {
        if (totalPedido >= 300.0) {
            return 0.0;
        }
        return 5.0 + 2.0 * this.peso;
    }

    @Override
    public String getTipoProduto() {
        return "Físico";
    }

    @Override
    public boolean temEstoqueDisponivel(int quantidade) {
        return quantidade > 0 && this.getEstoque() >= quantidade;
    }

    @Override
    public String getDetalhesEspecificos() {
        return String.format(Locale.forLanguageTag("pt-BR"),
                "Peso: %.2f kg | Estoque: %d un.", this.peso, this.getEstoque());
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (peso < 0) {
            throw new IllegalArgumentException("Peso do produto físico não pode ser negativo.");
        }
        this.peso = peso;
    }
}
