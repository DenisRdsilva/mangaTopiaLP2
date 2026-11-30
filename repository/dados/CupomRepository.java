package mangaTopiaLP2.repository.Dados;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import mangaTopiaLP2.exception.pedido.CupomInvalidoException;
import mangaTopiaLP2.models.promocao.CupomDesconto;
import mangaTopiaLP2.repository.BancoDadosMemoria;

/** Guarda e busca os cupons na lista do BancoDadosMemoria. */
public class CupomRepository {

    private final BancoDadosMemoria banco;

    public CupomRepository(BancoDadosMemoria banco) {
        this.banco = banco;
    }

    /** Cadastra um cupom novo. Não aceita dois cupons com o mesmo código. */
    public void salvar(CupomDesconto cupom) {
        if (cupom == null) {
            throw new CupomInvalidoException("Cupom não pode ser nulo.");
        }
        if (buscarPorCodigo(cupom.getCodigo()).isPresent()) {
            throw new CupomInvalidoException("Já existe um cupom com o código " + cupom.getCodigo() + ".");
        }
        banco.getCupons().add(cupom);
    }

    public Optional<CupomDesconto> buscarPorCodigo(String codigo) {
        if (codigo == null) return Optional.empty();
        String procurado = codigo.trim().toUpperCase();
        return banco.getCupons().stream()
                .filter(c -> c.getCodigo().equals(procurado))
                .findFirst();
    }

    /** Devolve o cupom ou lança CupomInvalidoException se não existir. */
    public CupomDesconto obterPorCodigo(String codigo) {
        return buscarPorCodigo(codigo).orElseThrow(
                () -> new CupomInvalidoException("Cupom " + codigo + " não encontrado."));
    }

    public List<CupomDesconto> listarTodos() {
        return new ArrayList<>(banco.getCupons()); // cópia, para ninguém mexer na lista original
    }

    public boolean remover(String codigo) {
        return buscarPorCodigo(codigo).map(banco.getCupons()::remove).orElse(false);
    }
}
