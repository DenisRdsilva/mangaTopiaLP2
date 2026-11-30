package exception.pedido;

import exception.MangaTopiaException;

public class CancelamentoPedidoInvalidoException extends MangaTopiaException {
    private static final long serialVersionUID = 1L;

    public CancelamentoPedidoInvalidoException(String mensagem) {
        super(mensagem);
    }
}