package model;

public class PagamentoCartao extends FormaPagamento{
    private int parcelas;
    public PagamentoCartao(int parcelas){
        super("Cartão");
        if (parcelas < 1 || parcelas > 6)
            throw new IllegalArgumentException("Só e possível dividir até 6x");
        this.parcelas = parcelas;
    }

    @Override
    public double calcularTotalPagamento(double totalPedido){
        if (this.parcelas <= 3)
            return totalPedido;
        return totalPedido * Math.pow(1.02, this.parcelas);
    }

    @Override
    public String obterDetalhesPagamento(){
        if (this.parcelas <=3)
            return "Forma de pagamento: " + getNome() + " (" + this.parcelas + "x sem juros)";
        return "Forma de pagamento: " + getNome() + " (" + this.parcelas + "x com juros de 2% a.m.)";
    }

    public int getParcelas() {
        return parcelas;
    }
}
