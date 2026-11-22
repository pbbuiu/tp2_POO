package model;

public class ProdutoFisico extends Produto{
    private double peso;
    
    public ProdutoFisico(){
        super();
        this.peso = 0;
    }

    public ProdutoFisico(String nome, double preco, int codigo, String descricao, String categoria, int estoque, double peso){
        super(nome, preco, codigo, descricao, categoria, estoque);  
        this.peso = peso;
    }

    @Override 
    public double calcularFrete(double totalPedido){
        if (totalPedido >= 300)
            return 0.0;
        return 5 + 2 * this.peso;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }
}
