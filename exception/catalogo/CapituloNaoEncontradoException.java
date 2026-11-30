package exception.catalogo;

public class CapituloNaoEncontradoException
        extends RuntimeException {

    public CapituloNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
