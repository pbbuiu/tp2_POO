package exception;

//Exceção lançada quando uma operação envolvendo pedido viola alguma regra de negócio (carrinho vazio, cancelamento não permitido, etc.).
public class PedidoInvalidoException extends Exception {
    public PedidoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
