package exception.pedido;

import exception.MangaTopiaException;

public class PedidoNaoEncontradoException extends MangaTopiaException {
    private static final long serialVersionUID = 1L;

    public PedidoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}