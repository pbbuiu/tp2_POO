package model;

public enum StatusPedido{
    AGUARDANDO_PAGAMENTO("Aguardando Pagamento"),
    PAGO("Pago"),
    CANCELADO("Cancelado"),
    ENVIADO("Enviado");

    private final String descricao;

    StatusPedido(String descricao){
        this.descricao = descricao;
    }

    public String getDescricao(){
        return this.descricao;
    }

    @Override 
    public String toString(){
        return this.descricao;
    }
}