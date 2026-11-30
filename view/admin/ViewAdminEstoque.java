package view.admin;

import java.util.List;
import java.util.Scanner;

import exception.MangaTopiaException;
import models.catalogo.ItemCatalogo;
import models.catalogo.VolumeFisico;
import models.pedido.Pedido;
import service.LojaVirtualService;

public class ViewAdminEstoque {
    private final Scanner scanner;
    private final LojaVirtualService lojaService;

    public ViewAdminEstoque(Scanner scanner, LojaVirtualService lojaService) {
        this.scanner = scanner;
        this.lojaService = lojaService;
    }

    public void exibirMenuEstoqueELogistica() {
        boolean voltar = false;
        while (!voltar) {
            System.out.println("\n==============================================");
            System.out.println("    MANGATOPIA - GERENCIAMENTO DE ESTOQUE    ");
            System.out.println("==============================================");
            System.out.println("1. Listar Volumes Físicos em Estoque");
            System.out.println("2. Cadastrar Novo Volume Físico (Mangá Existente)");
            System.out.println("3. Cadastrar Novo Volume + Novo Mangá");
            System.out.println("4. Repor Estoque de um Volume");
            System.out.println("5. Remover Volume do Catálogo");
            System.out.println("6. Listar Todos os Pedidos");
            System.out.println("7. Despachar Pedido (PAGO -> ENVIADO)");
            System.out.println("8. Confirmar Entrega (ENVIADO -> ENTREGUE)");
            System.out.println("0. Voltar ao Menu Principal Admin");
            System.out.print("Escolha uma opção: ");

            String opcao = scanner.nextLine().trim();

            try {
                switch (opcao) {
                    case "1" -> listarEstoque();
                    case "2" -> cadastrarVolumeExistente();
                    case "3" -> cadastrarVolumeComMangaNovo();
                    case "4" -> reporEstoque();
                    case "5" -> removerVolume();
                    case "6" -> listarTodosPedidos();
                    case "7" -> despacharPedido();
                    case "8" -> confirmarEntrega();
                    case "0" -> voltar = true;
                    default -> System.out.println("[Aviso] Opção inválida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("[ERRO]: Valor numérico inválido.");
            } catch (MangaTopiaException | IllegalArgumentException e) {
                System.out.println("[ERRO]: " + e.getMessage());
            }
        }
    }

    private void listarEstoque() {
        System.out.println("\n--- ESTOQUE DE VOLUMES FÍSICOS ---");
        List<ItemCatalogo> itens = lojaService.listarCatalogoDisponivel();
        if (itens.isEmpty()) {
            System.out.println("Nenhum item cadastrado no catálogo físico.");
            return;
        }
        for (ItemCatalogo item : itens) {
            if (item instanceof VolumeFisico vf) {
                System.out.printf("[%s] %s | Base: R$ %.2f | Final (c/ frete): R$ %.2f | Estoque: %d un.\n",
                        vf.getId(), vf.getTitulo(), vf.getPrecoBase(),
                        vf.calcularPrecoFinal(), vf.getQuantidadeEstoque());
            }
        }
    }

    private void cadastrarVolumeExistente() throws MangaTopiaException {
        System.out.println("\n--- CADASTRAR VOLUME (MANGÁ EXISTENTE) ---");
        System.out.print("ID do Volume (ex: VOL-OPC-02): ");
        String idVol = scanner.nextLine().trim();

        System.out.print("ID do Mangá Base (ex: MNG-OPC): ");
        String idManga = scanner.nextLine().trim();

        System.out.print("Número do Volume: ");
        int numVol = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Preço Base (R$): ");
        double preco = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));

        System.out.print("Peso em gramas (ex: 210): ");
        double peso = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));

        System.out.print("Dimensões (ex: 13.7x20cm): ");
        String dimensoes = scanner.nextLine().trim();

        System.out.print("Quantidade inicial em estoque: ");
        int estoque = Integer.parseInt(scanner.nextLine().trim());

        VolumeFisico vf = lojaService.cadastrarVolumeFisico(
                idVol, idManga, preco, numVol, peso, dimensoes, estoque
        );
        System.out.println("[SUCESSO] Volume cadastrado: " + vf.getTitulo());
    }

    private void cadastrarVolumeComMangaNovo() throws MangaTopiaException {
        System.out.println("\n--- CADASTRAR VOLUME + NOVO MANGÁ ---");
        System.out.print("ID do Novo Mangá (ex: MNG-NRT): ");
        String idManga = scanner.nextLine().trim();

        System.out.print("Título do Mangá: ");
        String titulo = scanner.nextLine().trim();

        System.out.print("Autor: ");
        String autor = scanner.nextLine().trim();

        System.out.print("Faixa Etária (0 para Livre, 10, 12, 14, 16, 18): ");
        int faixa = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("ID do Volume (ex: VOL-NRT-01): ");
        String idVol = scanner.nextLine().trim();

        System.out.print("Número do Volume: ");
        int numVol = Integer.parseInt(scanner.nextLine().trim());

        System.out.print("Preço Base (R$): ");
        double preco = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));

        System.out.print("Peso em gramas: ");
        double peso = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));

        System.out.print("Dimensões (ex: 13.7x20cm): ");
        String dimensoes = scanner.nextLine().trim();

        System.out.print("Estoque inicial: ");
        int estoque = Integer.parseInt(scanner.nextLine().trim());

        VolumeFisico vf = lojaService.cadastrarVolumeComNovoManga(
                idVol, idManga, titulo, autor, faixa, preco, numVol, peso, dimensoes, estoque
        );
        System.out.println("[SUCESSO] Mangá e Volume cadastrados: " + vf.getTitulo());
    }

    private void reporEstoque() throws MangaTopiaException {
        System.out.print("\nID do Volume para reposição: ");
        String idVol = scanner.nextLine().trim();

        System.out.print("Quantidade a adicionar: ");
        int qtd = Integer.parseInt(scanner.nextLine().trim());

        lojaService.atualizarEstoqueVolume(idVol, qtd);
        System.out.println("[SUCESSO] Estoque atualizado!");
    }

    private void removerVolume() throws MangaTopiaException {
        System.out.print("\nID do Volume para remover: ");
        String idVol = scanner.nextLine().trim();

        lojaService.removerVolumeFisico(idVol);
        System.out.println("[SUCESSO] Volume removido do catálogo.");
    }

    private void listarTodosPedidos() {
        System.out.println("\n--- TODOS OS PEDIDOS DA LOJA ---");
        List<Pedido> pedidos = lojaService.listarTodosPedidos();
        if (pedidos.isEmpty()) {
            System.out.println("Nenhum pedido registrado até o momento.");
            return;
        }
        for (Pedido p : pedidos) {
            System.out.println(p);
        }
    }

    private void despacharPedido() throws MangaTopiaException {
        System.out.print("\nID do Pedido para despacho: ");
        String idPedido = scanner.nextLine().trim();

        System.out.print("Código de rastreio (ex: BR123456789RN): ");
        String rastreio = scanner.nextLine().trim();

        lojaService.despacharPedido(idPedido, rastreio);
        System.out.println("[SUCESSO] Pedido despachado! Status alterado para ENVIADO.");
    }

    private void confirmarEntrega() throws MangaTopiaException {
        System.out.print("\nID do Pedido entregue: ");
        String idPedido = scanner.nextLine().trim();

        lojaService.confirmarEntregaPedido(idPedido);
        System.out.println("[SUCESSO] Entrega confirmada! Status alterado para ENTREGUE.");
    }
}