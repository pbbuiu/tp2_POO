package model;

public class ProdutoDigital extends Produto{
private double tamArquivoMB;
    private String link;

    public ProdutoDigital(){
        super();
        this.tamArquivoMB = 0;
        this.link = "Sem link";
    }

    public ProdutoDigital(String nome, double preco, int codigo, String descricao, String categoria, double tamArquivoMB, String link){
        super(nome, preco, codigo, descricao, categoria, 999999);  
        this.tamArquivoMB = tamArquivoMB;
        this.link = link;
    }
    public double getTamArquivoMB() {
        return tamArquivoMB;
    }

    public void setTamArquivoMB(double tamArquivoMB) {
        this.tamArquivoMB = tamArquivoMB;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    @Override 
    public double calcularFrete(double totalPedido){
        return 0;
    }
}
