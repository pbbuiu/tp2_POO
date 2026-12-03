package model;

public abstract class Usuario {
    private String nome;
    private String login;
    private String senha;

    public Usuario(String nome, String login, String senha) {
        setNome(nome);
        setLogin(login);
        setSenha(senha);
    }

    public boolean autenticar(String login, String senha) { //Usado para entrar na conta do respectivo usuário
        if (login == null || senha == null) {
            return false;
        }
        return this.login.equals(login) && this.senha.equals(senha);
    }

    // Método abstrato para identificar o perfil polimorficamente
    public abstract String getTipoPerfil();

    public String getNome() {
        return this.nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public String getLogin() {
        return this.login;
    }

    public void setLogin(String login) {
        if (login == null || login.trim().isEmpty()) {
            throw new IllegalArgumentException("Login não pode ser vazio.");
        }
        this.login = login.trim();
    }

    public String getSenha() {
        return this.senha;
    }

    public void setSenha(String senha) {
        if (senha == null || senha.isEmpty()) {
            throw new IllegalArgumentException("Senha não pode ser vazia.");
        }
        this.senha = senha;
    }

    @Override
    public String toString() {
        return getTipoPerfil() + " - " + this.nome + " (Login: " + this.login + ")";
    }
}