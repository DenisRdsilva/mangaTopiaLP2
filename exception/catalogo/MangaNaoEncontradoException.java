package exception.catalogo;

public class MangaNaoEncontradoException
        extends RuntimeException {

    public MangaNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}