package model;

public abstract class Produto{
    private String nome;
    private double preco;
    private int codigo;
    private String descricao;
    private String categoria;
    private int estoque;

    public Produto(){
        this("Sem nome", 0, 0, "Produto cadastrado zerado", "Sem categoria", 0);
    }

    public Produto(String nome, double preco, int codigo, String descricao, String categoria, int estoque){
        this.nome = nome;
        this.preco = preco;
        this.codigo = codigo;
        this.descricao = descricao;
        this.categoria = categoria;
        this.estoque = estoque;
    }

    public abstract double calcularFrete(double totalPedido);

    public String getNome() {return nome;}
    public void setNome(String nome) {this.nome = nome;}

    public double getPreco() {return preco;}
    public void setPreco(double preco) {this.preco = preco;}

    public int getCodigo() {return codigo;}
    public void setCodigo(int codigo) {this.codigo = codigo;}

    public String getDescricao() {return descricao;}
    public void setDescricao(String descricao) {this.descricao = descricao;}

    public String getCategoria() {return categoria;}
    public void setCategoria(String categoria) {this.categoria = categoria;}

    public int getEstoque() {return estoque;}
    public void setEstoque(int estoque) {this.estoque = estoque;}    
}