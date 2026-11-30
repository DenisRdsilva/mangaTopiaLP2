package mangaTopiaLP2.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

import mangaTopiaLP2.exception.pedido.CupomInvalidoException;
import mangaTopiaLP2.models.promocao.CupomAssinante;
import mangaTopiaLP2.models.promocao.CupomDesconto;
import mangaTopiaLP2.models.promocao.CupomFreteGratis;
import mangaTopiaLP2.repository.Dados.CupomRepository;
import mangaTopiaLP2.service.validacoes.ValidacaoService;

/**
 * Cupons e relatórios:
 *  - cadastro de cupons (CRUD);
 *  - cálculo dos descontos de um pedido (Polimorfismo 2: cada cupom calcula do seu jeito);
 *  - relatórios de faturamento e itens mais vendidos.
 *
 * Esta classe NÃO chama métodos de Pedido nem de Assinatura: quem chama (o
 * LojaVirtualService do Dênis) passa os valores já prontos. Assim ela não quebra
 * se o nome de um método dos colegas mudar.
 */
public class PromocaoCupomService {

    private final CupomRepository cupomRepo;
    // Injetado pelo Main. Os meses de assinatura ativa são informados por quem chama
    // (que pergunta ao AssinaturaService), por isso aqui ele só fica guardado.
    private final AssinaturaService assinaturaService;

    public PromocaoCupomService(CupomRepository cupomRepo, AssinaturaService assinaturaService) {
        this.cupomRepo = cupomRepo;
        this.assinaturaService = assinaturaService;
    }

    // ------------------------------------------------------------------
    // CRUD de cupons (usado pelo menu do Administrador)
    // ------------------------------------------------------------------

    public void cadastrarCupom(CupomDesconto cupom) {
        cupomRepo.salvar(cupom);
    }

    public List<CupomDesconto> listarCupons() {
        return cupomRepo.listarTodos();
    }

    public CupomDesconto buscarCupom(String codigo) {
        return cupomRepo.obterPorCodigo(codigo);
    }

    public boolean removerCupom(String codigo) {
        return cupomRepo.remover(codigo);
    }

    // ------------------------------------------------------------------
    // Cálculo de descontos de um pedido
    // ------------------------------------------------------------------

    /** Resultado do cálculo (só leitura). */
    public static class ResultadoDesconto {
        private final double valorBruto;
        private final double totalDesconto;
        private final Map<String, Double> descontoPorCupom;

        ResultadoDesconto(double valorBruto, double totalDesconto, Map<String, Double> descontoPorCupom) {
            this.valorBruto = valorBruto;
            this.totalDesconto = totalDesconto;
            this.descontoPorCupom = Collections.unmodifiableMap(descontoPorCupom);
        }

        public double getValorBruto() { return valorBruto; }
        public double getTotalDesconto() { return totalDesconto; }
        public double getValorFinal() { return arredondar(valorBruto - totalDesconto); }
        /** Quanto cada cupom descontou (na ordem em que foram aplicados). */
        public Map<String, Double> getDescontoPorCupom() { return descontoPorCupom; }
    }

    /**
     * Calcula os descontos de um pedido.
     *
     * Sempre passe TODOS os códigos do pedido (os que já estavam nele + o novo).
     * Como o cálculo recomeça do zero, apertar "aplicar" várias vezes não desconta
     * duas vezes (Risco 4): um código repetido é recusado.
     *
     * @param subtotal           soma dos itens do pedido (sem frete)
     * @param valorFrete         frete do pedido (0 se só tiver itens digitais)
     * @param assinaturaAtiva    se o leitor tem assinatura no estado ATIVA
     * @param mesesAssinaturaAtiva há quantos meses a assinatura está ativa
     * @param codigosCupons      códigos informados pelo leitor (pode ser vazio)
     * @throws CupomInvalidoException            cupom inexistente, vencido, repetido ou sem direito
     * @throws LimiteDescontoExcedidoException   se os descontos passarem de 40% do valor bruto
     */
    public synchronized ResultadoDesconto calcularDescontos(double subtotal, double valorFrete,
            boolean assinaturaAtiva, int mesesAssinaturaAtiva, Collection<String> codigosCupons) {

        if (subtotal < 0 || valorFrete < 0) {
            throw new CupomInvalidoException("Valores do pedido não podem ser negativos.");
        }
        double valorBruto = arredondar(subtotal + valorFrete);

        Set<String> aplicados = new LinkedHashSet<>();
        Map<String, Double> porCupom = new LinkedHashMap<>();
        double total = 0.0;
        boolean temFreteGratis = false;

        for (String codigo : codigosCupons) {
            ValidacaoService.validarCupomNaoRepetido(aplicados, codigo);

            CupomDesconto cupom = cupomRepo.obterPorCodigo(codigo);
            cupom.validarUso(); // vencido?

            if (cupom instanceof CupomAssinante) {
                if (!assinaturaAtiva) {
                    throw new CupomInvalidoException("O cupom " + cupom.getCodigo()
                            + " é exclusivo para assinantes com assinatura ativa.");
                }
                ((CupomAssinante) cupom).setMesesAssinatura(mesesAssinaturaAtiva);
            } else if (cupom instanceof CupomFreteGratis) {
                ((CupomFreteGratis) cupom).setValorFrete(valorFrete);
                temFreteGratis = true;
            }

            // Polimorfismo: não importa o tipo do cupom, o método é o mesmo.
            double desconto = arredondar(Math.max(0.0, cupom.aplicarDesconto(subtotal)));
            aplicados.add(cupom.getCodigo());
            porCupom.put(cupom.getCodigo(), desconto);
            total += desconto;
        }

        // Regra 7: frete grátis automático para assinante ativo há mais de 6 meses
        // em compra acima de R$ 100 (se ele já não usou um cupom de frete grátis).
        if (!temFreteGratis && valorFrete > 0
                && CupomFreteGratis.elegivelFidelidade(assinaturaAtiva, mesesAssinaturaAtiva, subtotal)) {
            porCupom.put("FRETE-FIDELIDADE", arredondar(valorFrete));
            total += valorFrete;
        }

        total = arredondar(total);
        ValidacaoService.validarTetoDesconto(total, valorBruto); // Regra 9: máx. 40%
        return new ResultadoDesconto(valorBruto, total, porCupom);
    }

    // ------------------------------------------------------------------
    // Relatórios (funcionam com qualquer tipo de pedido)
    // ------------------------------------------------------------------

    /**
     * Soma o valor dos pedidos que passam no filtro.
     *
     * Exemplo de uso (os nomes dos métodos de Pedido podem ser outros):
     *   service.calcularFaturamento(pedidoRepo.listarTodos(),
     *           p -> p.getEstadoPedido() == EstadoPedido.CONFIRMADO,
     *           Pedido::getValorTotal);
     */
    public <P> double calcularFaturamento(Collection<P> pedidos, Predicate<P> contaNoFaturamento,
            ToDoubleFunction<P> valorTotal) {
        double soma = 0.0;
        for (P pedido : pedidos) {
            if (contaNoFaturamento.test(pedido)) {
                soma += valorTotal.applyAsDouble(pedido);
            }
        }
        return arredondar(soma);
    }

    /**
     * Itens mais vendidos, do maior para o menor.
     *
     * @param itensDoPedido devolve, para um pedido, um mapa "nome do item -> quantidade"
     * @param limite        quantos itens mostrar (0 ou menos = todos)
     */
    public <P> List<Map.Entry<String, Integer>> itensMaisVendidos(Collection<P> pedidos,
            Predicate<P> contaNaVenda, Function<P, Map<String, Integer>> itensDoPedido, int limite) {

        Map<String, Integer> contagem = new LinkedHashMap<>();
        for (P pedido : pedidos) {
            if (!contaNaVenda.test(pedido)) continue;
            for (Map.Entry<String, Integer> item : itensDoPedido.apply(pedido).entrySet()) {
                contagem.merge(item.getKey(), item.getValue(), Integer::sum);
            }
        }

        List<Map.Entry<String, Integer>> ranking = new ArrayList<>(contagem.entrySet());
        ranking.sort((a, b) -> {
            int porQuantidade = Integer.compare(b.getValue(), a.getValue());
            return porQuantidade != 0 ? porQuantidade : a.getKey().compareTo(b.getKey());
        });

        if (limite > 0 && ranking.size() > limite) {
            return new ArrayList<>(ranking.subList(0, limite));
        }
        return ranking;
    }

    /** Monta o texto do ranking para imprimir no terminal. */
    public static String formatarRanking(List<Map.Entry<String, Integer>> ranking) {
        if (ranking.isEmpty()) return "Nenhuma venda registrada.";
        StringBuilder sb = new StringBuilder();
        int posicao = 1;
        for (Map.Entry<String, Integer> e : ranking) {
            sb.append(String.format("%d. %s - %d unidade(s)%n", posicao++, e.getKey(), e.getValue()));
        }
        return sb.toString();
    }

    private static double arredondar(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
