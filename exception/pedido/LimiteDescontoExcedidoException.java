package exception.pedido;

import exception.MangaTopiaException;

/** Lançada quando a soma dos descontos passa de 40% do valor bruto do pedido. */
public class LimiteDescontoExcedidoException extends MangaTopiaException {
    private static final long serialVersionUID = 1L;

    public LimiteDescontoExcedidoException(String mensagem) {
        super(mensagem);
    }
}
