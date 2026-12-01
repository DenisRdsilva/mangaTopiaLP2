package view.leitor;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Scanner;

import exception.MangaTopiaException;
import models.assinatura.Assinatura;
import models.catalogo.VolumeFisico;
import models.enums.EstadoAssinatura;
import models.pedido.ItemPedido;
import models.pedido.Pedido;
import models.promocao.CupomAssinante;
import models.promocao.CupomDesconto;
import models.promocao.CupomFreteGratis;
import repository.BancoDadosMemoria;
import service.LojaVirtualService;

public class ViewLojaCarrinho {
    private final Scanner scanner;
    private final LojaVirtualService lojaService;
    private final BancoDadosMemoria banco;

    public ViewLojaCarrinho(Scanner scanner, LojaVirtualService lojaService, BancoDadosMemoria banco) {
        this.scanner = scanner;
        this.lojaService = lojaService;
        this.banco = banco;
    }

    public void exibirMenuLoja(String leitorId) {
        Pedido carrinhoAtual = lojaService.criarNovoPedido(leitorId);

        while (true) {
            int qtdItensCarrinho = carrinhoAtual.getItens().stream()
                    .mapToInt(ItemPedido::getQuantidade)
                    .sum();

            System.out.println("\n==============================================");
            System.out.println("        LOJA FISICA & CHECKOUT MANGATOPIA     ");
            System.out.println("        Carrinho Atual: " + qtdItensCarrinho + " item(ns)");
            System.out.println("==============================================");
            System.out.println("1. Ver Vitrine de Volumes Fisicos");
            System.out.println("2. Adicionar Volume ao Carrinho");
            System.out.println("3. Ver Carrinho / Aplicar Cupom / Checkout");
            System.out.println("4. Meus Pedidos e Rastreamento");
            System.out.println("5. Cancelar um Pedido");
            System.out.println("0. Voltar ao Menu do Leitor");
            System.out.print("Escolha uma opcao: ");

            String opcao = scanner.nextLine().trim();

            switch (opcao) {
                case "1" -> listarVitrine();
                case "2" -> adicionarAoCarrinho(carrinhoAtual);
                case "3" -> {
                    boolean finalizado = exibirCheckout(carrinhoAtual);
                    if (finalizado) {
                        carrinhoAtual = lojaService.criarNovoPedido(leitorId);
                    }
                }
                case "4" -> listarMeusPedidos(leitorId);
                case "5" -> cancelarMeuPedido(leitorId);
                case "0" -> {
                    return;
                }
                default -> System.out.println("[Aviso] Opcao invalida.");
            }
        }
    }

    private void listarVitrine() {
        List<VolumeFisico> volumes = lojaService.listarVolumesFisicosEmEstoque();
        System.out.println("\n----- VOLUMES FISICOS DISPONIVEIS -----");
        if (volumes.isEmpty()) {
            System.out.println("Nenhum volume fisico em estoque no momento.");
            return;
        }
        for (VolumeFisico vf : volumes) {
            System.out.printf("ID: %-10s | %s (Vol. %d) | Preco Final (c/ frete): R$ %.2f | Estoque: %d un.%n",
                    vf.getId(),
                    vf.getManga().getTitulo(),
                    vf.getNumeroVolume(),
                    vf.calcularPrecoFinal(),
                    vf.getQuantidadeEstoque());
        }
    }

    private void adicionarAoCarrinho(Pedido carrinho) {
        listarVitrine();
        System.out.print("\nDigite o ID do Volume (ex: VOL-OPC-01) ou 0 para voltar: ");
        String idVolume = scanner.nextLine().trim().toUpperCase();
        if (idVolume.equals("0") || idVolume.isBlank()) return;

        System.out.print("Quantidade desejada: ");
        try {
            int qtd = Integer.parseInt(scanner.nextLine().trim());
            if (qtd <= 0) {
                System.out.println("[Aviso] A quantidade deve ser maior que zero.");
                return;
            }
            lojaService.adicionarProdutoAoPedido(carrinho, idVolume, qtd);
            System.out.println("[Sucesso] Produto adicionado ao carrinho!");
        } catch (NumberFormatException e) {
            System.out.println("[Aviso] Quantidade invalida.");
        } catch (MangaTopiaException e) {
            System.out.println("[Erro] " + e.getMessage());
        }
    }

    private boolean exibirCheckout(Pedido carrinho) {
        while (true) {
            System.out.println("\n==============================================");
            System.out.println("              CARRINHO E CHECKOUT             ");
            System.out.println("==============================================");

            if (carrinho.getItens().isEmpty()) {
                System.out.println("Seu carrinho esta vazio.");
                return false;
            }

            for (ItemPedido item : carrinho.getItens()) {
                System.out.printf("- %s | Qtd: %d | Unit.: R$ %.2f | Subtotal: R$ %.2f%n",
                        item.getItem().getTitulo(),
                        item.getQuantidade(),
                        item.getItem().calcularPrecoFinal(),
                        item.calcularSubtotal());
            }

            System.out.println("----------------------------------------------");
            System.out.printf("VALOR TOTAL A PAGAR: R$ %.2f%n", carrinho.calcularValorFinal());
            System.out.println("----------------------------------------------");
            System.out.println("1. Aplicar Cupom de Desconto");
            System.out.println("2. Finalizar Compra e Pagar (Checkout)");
            System.out.println("3. Esvaziar Carrinho");
            System.out.println("0. Continuar Comprando");
            System.out.print("Escolha uma opcao: ");

            String op = scanner.nextLine().trim();

            switch (op) {
                case "1" -> aplicarCupom(carrinho);
                case "2" -> {
                    System.out.printf("Confirmar pagamento de R$ %.2f? (S/N): ", carrinho.calcularValorFinal());
                    if (scanner.nextLine().trim().equalsIgnoreCase("S")) {
                        try {
                            lojaService.finalizarEPagarPedido(carrinho);
                            System.out.println("\n==============================================");
                            System.out.println("   PAGAMENTO CONFIRMADO! PEDIDO REALIZADO!    ");
                            System.out.println("   Codigo do Pedido: " + carrinho.getId());
                            System.out.println("   Status          : " + carrinho.getEstado());
                            System.out.println("==============================================");
                            return true;
                        } catch (MangaTopiaException e) {
                            System.out.println("[Erro no Checkout] " + e.getMessage());
                        }
                    } else {
                        System.out.println("[Info] Pagamento cancelado.");
                    }
                }
                case "3" -> {
                    carrinho.getItens().clear();
                    System.out.println("[Info] Carrinho esvaziado.");
                    return false;
                }
                case "0" -> {
                    return false;
                }
                default -> System.out.println("[Aviso] Opcao invalida.");
            }
        }
    }

    private void aplicarCupom(Pedido carrinho) {
        System.out.println("\nCupons disponiveis para teste:");
        for (CupomDesconto c : banco.getCupons()) {
            System.out.printf(" -> %-14s : %s%n", c.getCodigo(), c.getDescricao());
        }
        System.out.print("Digite o codigo do cupom: ");
        String codigo = scanner.nextLine().trim().toUpperCase();

        CupomDesconto cupomEncontrado = banco.getCupons().stream()
                .filter(c -> c.getCodigo().equalsIgnoreCase(codigo))
                .findFirst()
                .orElse(null);

        if (cupomEncontrado == null) {
            System.out.println("[Aviso] Cupom '" + codigo + "' nao encontrado.");
            return;
        }

        try {
            cupomEncontrado.validarUso();

            if (cupomEncontrado instanceof CupomAssinante cupomAss) {
                int mesesAtivos = calcularMesesAssinaturaAtiva(carrinho.getLeitorId());
                if (mesesAtivos <= 0) {
                    System.out.println("[Aviso] Este cupom exige assinatura ATIVA.");
                    return;
                }
                cupomAss.setMesesAssinatura(mesesAtivos);
            } else if (cupomEncontrado instanceof CupomFreteGratis cupomFrete) {
                double freteTotal = calcularFreteCarrinho(carrinho);
                cupomFrete.setValorFrete(freteTotal);
            }

            lojaService.aplicarCupomNoPedido(carrinho, cupomEncontrado);
            System.out.println("[Sucesso] Cupom '" + cupomEncontrado.getCodigo() + "' aplicado!");

        } catch (Exception e) {
            System.out.println("[Erro] " + e.getMessage());
        }
    }

    private int calcularMesesAssinaturaAtiva(String leitorId) {
        for (Assinatura a : banco.getAssinaturas()) {
            if (a.getUsuarioID().equalsIgnoreCase(leitorId)
                    && a.getEstado() == EstadoAssinatura.ATIVA) {
                long mesesDecorridos = (a.getDataInicio() != null)
                        ? ChronoUnit.MONTHS.between(a.getDataInicio(), LocalDate.now())
                        : 0;
                return Math.max(1, Math.max((int) mesesDecorridos, a.getPlano().getDuracaoMeses()));
            }
        }
        return 0;
    }

    private double calcularFreteCarrinho(Pedido carrinho) {
        double freteTotal = 0.0;
        for (ItemPedido ip : carrinho.getItens()) {
            if (ip.getItem() instanceof VolumeFisico vf) {
                double freteUnitario = Math.max(0.0, vf.calcularPrecoFinal() - vf.getPrecoBase());
                freteTotal += freteUnitario * ip.getQuantidade();
            }
        }
        return freteTotal;
    }

    private void listarMeusPedidos(String leitorId) {
        List<Pedido> pedidos = lojaService.listarPedidosDoLeitor(leitorId);
        System.out.println("\n----- MEUS PEDIDOS -----");
        if (pedidos.isEmpty()) {
            System.out.println("Voce ainda nao realizou nenhum pedido.");
            return;
        }
        for (Pedido p : pedidos) {
            System.out.printf("Pedido: %-10s | Status: %-10s | Total: R$ %.2f%n",
                    p.getId(), p.getEstado(), p.calcularValorFinal());
        }
    }

    private void cancelarMeuPedido(String leitorId) {
        listarMeusPedidos(leitorId);
        System.out.print("\nDigite o ID do pedido para cancelar (ou 0 para voltar): ");
        String idPedido = scanner.nextLine().trim().toUpperCase();
        if (idPedido.equals("0") || idPedido.isBlank()) return;

        try {
            lojaService.cancelarPedido(idPedido, leitorId);
            System.out.println("[Sucesso] Pedido '" + idPedido + "' cancelado e estoque estornado!");
        } catch (MangaTopiaException e) {
            System.out.println("[Erro] " + e.getMessage());
        }
    }
}