package model;

import exception.EstoqueInsuficienteException;
import java.util.Locale;


// Classe abstrata base para todos os produtos da loja virtual.
 
public abstract class Produto {
    private String nome;
    private double preco;
    private int codigo;
    private String descricao;
    private String categoria;
    private int estoque;

    public Produto() {
        this("Sem nome", 0, 0, "Produto cadastrado zerado", "Sem categoria", 0);
    }

    public Produto(String nome, double preco, int codigo, String descricao, String categoria, int estoque) {
        setNome(nome);
        setPreco(preco);
        setCodigo(codigo);
        setDescricao(descricao);
        setCategoria(categoria);
        setEstoque(estoque);
    }

    
    //Calcula o frete unitário do produto de acordo com o subtotal do pedido.
     
    public abstract double calcularFrete(double totalPedido);

    
    //Retorna o tipo do produto ("Físico" ou "Digital")
     
    public abstract String getTipoProduto();

    
    //Verifica se há disponibilidade para a quantidade informada.
     
    public abstract boolean temEstoqueDisponivel(int quantidade);

    
    //Retorna uma descrição dos atributos específicos de cada subclasse
     
    public abstract String getDetalhesEspecificos();

    
    //reduz o estoque do produto após a finalização de uma compra
     
    public void baixarEstoque(int quantidade) throws EstoqueInsuficienteException {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade para baixa deve ser maior que zero.");
        }
        if (!temEstoqueDisponivel(quantidade)) {
            throw new EstoqueInsuficienteException(
                    "Estoque insuficiente para '" + this.nome + "'. Disponível: " + this.estoque + ".");
        }
        this.estoque -= quantidade;
    }

    
    //Devolve a quantidade ao estoque (ex.: no cancelamento de um pedido).

    public void reporEstoque(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade para reposição deve ser maior que zero.");
        }
        this.estoque += quantidade;
    }

    // Getters e Setters com validação (encapsulamento)
    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do produto não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        if (preco < 0) {
            throw new IllegalArgumentException("Preço não pode ser negativo.");
        }
        this.preco = preco;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        if (codigo < 0) {
            throw new IllegalArgumentException("Código do produto não pode ser negativo.");
        }
        this.codigo = codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = (descricao == null) ? "" : descricao.trim();
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("Categoria não pode ser vazia.");
        }
        this.categoria = categoria.trim();
    }

    public int getEstoque() {
        return estoque;
    }

    public void setEstoque(int estoque) {
        if (estoque < 0) {
            throw new IllegalArgumentException("Estoque não pode ser negativo.");
        }
        this.estoque = estoque;
    }

    @Override
    public String toString() {
        return String.format(Locale.forLanguageTag("pt-BR"),
                "[%d] %s (%s) - R$ %.2f", codigo, nome, getTipoProduto(), preco);
    }
}
