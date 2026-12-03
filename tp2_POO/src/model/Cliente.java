package model;

public class Cliente extends Usuario {
    private Carrinho carrinho;

    public Cliente(String nome, String login, String senha) {
        super(nome, login, senha);
        this.carrinho = new Carrinho();
    }

    @Override
    public String getTipoPerfil() {
        return "Cliente";
    }

    public Carrinho getCarrinho() {
        return this.carrinho;
    }

    @Override
    public String toString() {
        return super.toString();
    }
}
