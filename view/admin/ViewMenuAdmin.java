package view.admin;

import java.util.Scanner;

import models.usuario.Usuario;
import service.LojaVirtualService;
import service.autenticacao.AutenticacaoService;
import service.catalogo.CatalogoService;
import view.ViewLogin;
import view.admin.catalogo.TelaCapitulo;
import view.admin.catalogo.TelaMangas;
import view.admin.ViewGestaoCupons;

public class ViewMenuAdmin {
    private final Scanner scanner;
    private final AutenticacaoService authService;
    private final CatalogoService catalogoDigitalService;
    private final ViewAdminEstoque viewEstoque;
    private final ViewGestaoCupons viewGestaoCupons;
    private final ViewLogin viewLogin;

    public ViewMenuAdmin(Scanner scanner, AutenticacaoService authService,
            CatalogoService catalogoDigitalService,
            LojaVirtualService lojaService, ViewGestaoCupons viewGestaoCupons, ViewLogin viewLogin) {
        this.scanner = scanner;
        this.authService = authService;
        this.catalogoDigitalService = catalogoDigitalService;
        this.viewEstoque = new ViewAdminEstoque(scanner, lojaService);
        this.viewGestaoCupons = viewGestaoCupons;
        this.viewLogin = viewLogin;
    }

    public void exibirMenu() {
        Usuario admin = authService.getUsuarioLogado();

        while (authService.estaLogado()) {
            System.out.println("\n==============================================");
            System.out.println("   MANGATOPIA - PERFIL ADMINISTRATIVO DE " + admin.getNome().toUpperCase());
            System.out.println("==============================================");
            System.out.println("1. Gerenciar Estoque Físico e Entregas");
            System.out.println("2. Cadastrar Novo Mangá (Catálogo Digital)");
            System.out.println("3. Cadastrar Novo Capítulo (Catálogo Digital)");
            System.out.println("4. Gerenciar Cupons Promocionais");
            System.out.println("5. Alterar Minha Senha");
            System.out.println("0. Sair da Conta (Logout)");
            System.out.print("Escolha uma opção: ");

            String opcao = scanner.nextLine().trim();

            switch (opcao) {
                case "1" -> viewEstoque.exibirMenuEstoqueELogistica();
                case "2" -> TelaMangas.executar(scanner, catalogoDigitalService);
                case "3" -> TelaCapitulo.executar(scanner, catalogoDigitalService);
                case "4" -> viewGestaoCupons.exibirMenuCupons();
                case "5" -> viewLogin.realizarAlteracaoSenha();
                case "0" -> {
                    authService.logout();
                    System.out.println("[Info] Logout administrativo realizado.");
                }
                default -> System.out.println("[Aviso] Opção inválida.");
            }
        }
    }
}