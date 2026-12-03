package model;


public abstract class FormaPagamento {
    private String nome;

    public FormaPagamento(String nome){
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }
    
    public abstract double calcularTotalPagamento(double totalPedido); //Calcula o valor final a depender da forma de pagamento
    public abstract String obterDetalhesPagamento(); //Obtem a forma de pagemento e suas características
}