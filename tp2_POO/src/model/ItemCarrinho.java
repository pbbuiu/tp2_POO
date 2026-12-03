package model;

import exception.EstoqueInsuficienteException;

// Representa um item (produto e quantidade) presente no carrinho ou em um pedido.
public class ItemCarrinho {
    private Produto produto;
    private int quantidade;
    // Quando >= 0, preserva o preço unitário no momento em que o pedido foi fechado
    private double precoUnitarioFixo;

    public ItemCarrinho(Produto produto, int quantidade) throws EstoqueInsuficienteException {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo.");
        }
        this.produto = produto;
        this.precoUnitarioFixo = -1.0;
        this.setQuantidade(quantidade);
    }

    // Construtor interno usado para registrar itens de pedidos já finalizados ou carregados do arquivo, sem revalidar o estoque atual do produto.
    private ItemCarrinho(Produto produto, int quantidade, double precoUnitarioFixo) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto não pode ser nulo.");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que 0.");
        }
        this.produto = produto;
        this.quantidade = quantidade;
        this.precoUnitarioFixo = precoUnitarioFixo;
    }

    public static ItemCarrinho criarParaHistorico(Produto produto, int quantidade, double precoUnitario) {
        return new ItemCarrinho(produto, quantidade, precoUnitario);
    }

    public double getPrecoUnitario() {
        return (this.precoUnitarioFixo >= 0) ? this.precoUnitarioFixo : this.produto.getPreco();
    }

    public double getSubTotal() {
        return this.getPrecoUnitario() * this.quantidade;
    }

    // Getters e Setters
    public Produto getProduto() {
        return produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) throws EstoqueInsuficienteException {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que 0.");
        }
        if (!produto.temEstoqueDisponivel(quantidade)) {
            throw new EstoqueInsuficienteException(
                    "Quantidade indisponível no estoque para '" + produto.getNome()
                            + "' (disponível: " + produto.getEstoque() + ").");
        }
        this.quantidade = quantidade;
    }
}
