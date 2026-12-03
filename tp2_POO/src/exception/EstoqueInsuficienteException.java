package exception;

// Exceção lançada quando a quantidade solicitada de um produto excede o estoque disponível.

public class EstoqueInsuficienteException extends Exception {
    public EstoqueInsuficienteException(String mensagem) {
        super(mensagem);
    }
}
