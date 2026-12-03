package exception;

//Exceção lançada quando ocorre erro na leitura ou gravação dos arquivos de persistência (.txt).

public class PersistenciaException extends Exception {
    public PersistenciaException(String mensagem) {
        super(mensagem);
    }

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
