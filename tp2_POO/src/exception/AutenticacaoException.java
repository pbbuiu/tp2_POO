package exception;

// Exceção lançada em falhas de autenticação ou cadastro de usuário(credenciais inválidas, login já existente, etc.).

public class AutenticacaoException extends Exception {
    public AutenticacaoException(String mensagem) {
        super(mensagem);
    }
}
