package model;
public class PagamentoBoleto extends FormaPagamento{
    public PagamentoBoleto(){
        super("Boleto");
    }

    @Override 
    public double calcularTotalPagamento (double totalPedido){
        return totalPedido;
    }

    @Override 
    public String obterDetalhesPagamento(){
        return "Forma de pagamento: " + getNome() + " (Sem descontos e juros)";
    }
}