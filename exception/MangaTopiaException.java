package mangaTopiaLP2.exception;

/**
 * Exceção base do sistema (Passo Zero do grupo).
 * Todas as exceções personalizadas herdam dela.
 */
public class MangaTopiaException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public MangaTopiaException(String mensagem) {
        super(mensagem);
    }

    public MangaTopiaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
