package exception.pedido;

import exception.MangaTopiaException;

public class EstoqueInsuficienteException extends MangaTopiaException {
    private static final long serialVersionUID = 1L;

    public EstoqueInsuficienteException(String mensagem) {
        super(mensagem);
    }
}