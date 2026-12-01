package view.admin;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import exception.MangaTopiaException;
import models.promocao.CupomAssinante;
import models.promocao.CupomDesconto;
import models.promocao.CupomFreteGratis;
import service.PromocaoCupomService;

public class ViewGestaoCupons {
    private final Scanner scanner;
    private final PromocaoCupomService cupomService;
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ViewGestaoCupons(Scanner scanner, PromocaoCupomService cupomService) {
        this.scanner = scanner;
        this.cupomService = cupomService;
    }

    public void exibirMenuCupons() {
        while (true) {
            System.out.println("\n==============================================");
            System.out.println("       GESTAO DE CUPONS PROMOCIONAIS          ");
            System.out.println("==============================================");
            System.out.println("1. Listar Cupons Cadastrados");
            System.out.println("2. Cadastrar Cupom de Assinante (Desconto Progressivo)");
            System.out.println("3. Cadastrar Cupom de Frete Gratis");
            System.out.println("4. Remover Cupom");
            System.out.println("0. Voltar ao Menu Admin");
            System.out.print("Escolha uma opcao: ");

            String opcao = scanner.nextLine().trim();

            switch (opcao) {
                case "1" -> listarCupons();
                case "2" -> cadastrarCupomAssinante();
                case "3" -> cadastrarCupomFreteGratis();
                case "4" -> removerCupom();
                case "0" -> {
                    return;
                }
                default -> System.out.println("[Aviso] Opcao invalida.");
            }
        }
    }

    private void listarCupons() {
        List<CupomDesconto> lista = cupomService.listarTodos();
        System.out.println("\n----- CUPONS CADASTRADOS NO SISTEMA -----");
        if (lista.isEmpty()) {
            System.out.println("Nenhum cupom cadastrado.");
            return;
        }
        for (CupomDesconto c : lista) {
            String tipo = (c instanceof CupomAssinante) ? "Assinante (2%/mes)"
                    : (c instanceof CupomFreteGratis cfg) ? String.format("Frete Gratis (Min: R$ %.2f)", cfg.getValorMinimo())
                    : "Promocional";
            String validadeStr = (c.getValidade() != null) ? c.getValidade().format(FMT_DATA) : "Sem validade";
            String status = c.estaVencido() ? "[VENCIDO]" : "[ATIVO]";

            System.out.printf("%-14s | %-28s | Validade: %-10s | %s%n   Descricao: %s%n",
                    c.getCodigo(), tipo, validadeStr, status, c.getDescricao());
        }
    }

    private void cadastrarCupomAssinante() {
        System.out.println("\n----- NOVO CUPOM DE ASSINANTE -----");
        System.out.print("Codigo do cupom (ex: VIP2026): ");
        String codigo = scanner.nextLine().trim();

        System.out.print("Descricao promocional: ");
        String descricao = scanner.nextLine().trim();

        LocalDate validade = lerDataOpcional();
        if (validade != null && validade.isBefore(LocalDate.now())) {
            System.out.println("[Aviso] Atencao: voce informou uma data ja vencida.");
        }

        try {
            CupomAssinante criado = cupomService.cadastrarCupomAssinante(codigo, descricao, validade);
            System.out.println("[Sucesso] Cupom de assinante '" + criado.getCodigo() + "' cadastrado!");
        } catch (MangaTopiaException e) {
            System.out.println("[Erro] " + e.getMessage());
        }
    }

    private void cadastrarCupomFreteGratis() {
        System.out.println("\n----- NOVO CUPOM DE FRETE GRATIS -----");
        System.out.print("Codigo do cupom (ex: FRETEZERO): ");
        String codigo = scanner.nextLine().trim();

        System.out.print("Descricao promocional: ");
        String descricao = scanner.nextLine().trim();

        System.out.print("Valor minimo do pedido em R$ (ex: 80.00): ");
        double valorMinimo;
        try {
            valorMinimo = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
        } catch (NumberFormatException e) {
            System.out.println("[Aviso] Valor minimo invalido.");
            return;
        }

        LocalDate validade = lerDataOpcional();

        try {
            CupomFreteGratis criado = cupomService.cadastrarCupomFreteGratis(
                    codigo, descricao, validade, valorMinimo);
            System.out.println("[Sucesso] Cupom de frete gratis '" + criado.getCodigo() + "' cadastrado!");
        } catch (MangaTopiaException e) {
            System.out.println("[Erro] " + e.getMessage());
        }
    }

    private void removerCupom() {
        listarCupons();
        System.out.print("\nDigite o codigo do cupom para remover (ou 0 para cancelar): ");
        String codigo = scanner.nextLine().trim();
        if (codigo.equals("0") || codigo.isBlank()) return;

        try {
            cupomService.removerCupom(codigo);
            System.out.println("[Sucesso] Cupom '" + codigo.toUpperCase() + "' removido.");
        } catch (MangaTopiaException e) {
            System.out.println("[Erro] " + e.getMessage());
        }
    }

    private LocalDate lerDataOpcional() {
        while (true) {
            System.out.print("Data de validade (dd/MM/yyyy) ou Enter para sem prazo: ");
            String entrada = scanner.nextLine().trim();
            if (entrada.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(entrada, FMT_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("[Aviso] Formato invalido. Use dd/MM/yyyy (ex: 31/12/2026).");
            }
        }
    }
}