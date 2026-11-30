package exception;

/** Lançada quando não é possível ler ou gravar o arquivo de dados. */
public class FalhaPersistenciaException extends MangaTopiaException {
    private static final long serialVersionUID = 1L;

    public FalhaPersistenciaException(String mensagem) {
        super(mensagem);
    }

    public FalhaPersistenciaException(String mensagem, Throwable causa) {
        super(mensagem);
        initCause(causa); // guarda o erro original (a exceção base só tem o construtor com String)
    }
}
