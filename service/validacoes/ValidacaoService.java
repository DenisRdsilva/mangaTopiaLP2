package mangaTopiaLP2.service.validacoes;

import java.util.Collection;

import mangaTopiaLP2.exception.pedido.CupomInvalidoException;
import mangaTopiaLP2.exception.pedido.LimiteDescontoExcedidoException;

/** Validações transversais (usadas no checkout). */
public class ValidacaoService {

    public static final double TETO_DESCONTO = 0.40; // 40% do valor bruto

    private ValidacaoService() { }

    /** Regra 9: a soma dos descontos nunca pode passar de 40% do valor bruto. */
    public static void validarTetoDesconto(double totalDescontos, double valorBruto) {
        double limite = valorBruto * TETO_DESCONTO;
        if (totalDescontos > limite + 0.0001) { // folguinha para erro de arredondamento
            throw new LimiteDescontoExcedidoException(String.format(
                    "Descontos de R$ %.2f passam do limite de R$ %.2f (40%% do pedido).",
                    totalDescontos, limite));
        }
    }

    /** Risco 4: o mesmo cupom não pode ser aplicado duas vezes no pedido (idempotência). */
    public static void validarCupomNaoRepetido(Collection<String> codigosAplicados, String codigo) {
        if (codigo != null && codigosAplicados.contains(codigo.trim().toUpperCase())) {
            throw new CupomInvalidoException("O cupom " + codigo + " já foi aplicado neste pedido.");
        }
    }
}
