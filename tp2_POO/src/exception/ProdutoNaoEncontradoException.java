package exception;


// Exceção lançada quando um produto buscado não existe no catálogo.

public class ProdutoNaoEncontradoException extends Exception {
    public ProdutoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
