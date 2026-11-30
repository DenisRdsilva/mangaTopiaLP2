package mangaTopiaLP2.exception.pedido;

import mangaTopiaLP2.exception.MangaTopiaException;

/**
 * Lançada quando o cupom é inválido: código vazio, inexistente,
 * vencido ou já aplicado no pedido.
 */
public class CupomInvalidoException extends MangaTopiaException {
    private static final long serialVersionUID = 1L;

    public CupomInvalidoException(String mensagem) {
        super(mensagem);
    }
}
