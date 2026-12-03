package model;

public class PagamentoPix extends FormaPagamento{
    public PagamentoPix(){
        super("Pix");
    }

    @Override 
    public double calcularTotalPagamento(double totalPedido){
        return totalPedido * 0.95;
    }

    @Override 
    public String obterDetalhesPagamento(){
        return "Forma de pagamento: " + this.getNome() + " (5% de desconto)";
    }

    
}