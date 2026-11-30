package view.leitor;

import java.util.Scanner;

import models.usuario.Usuario;
import service.autenticacao.AutenticacaoService;
import service.catalogo.CatalogoService;
import view.ViewLogin;
import view.admin.catalogo.TelaConsultaCatalogo;

public class ViewMenuLeitor {
    private final Scanner scanner;
    private final AutenticacaoService authService;
    private final CatalogoService catalogoDigitalService;
    private final ViewLojaCarrinho viewLoja;
    private final ViewLogin viewLogin;

    public ViewMenuLeitor(Scanner scanner, AutenticacaoService authService,
                          CatalogoService catalogoDigitalService,
                          ViewLojaCarrinho viewLoja, ViewLogin viewLogin) {
        this.scanner = scanner;
        this.authService = authService;
        this.catalogoDigitalService = catalogoDigitalService;
        this.viewLoja = viewLoja;
        this.viewLogin = viewLogin;
    }

    public void exibirMenu() {
        Usuario leitor = authService.getUsuarioLogado();

        while (authService.estaLogado()) {
            System.out.println("\n==============================================");
            System.out.println("   MANGATOPIA - PERFIL DE (" + leitor.getNome() + ")");
            System.out.println("==============================================");
            System.out.println("1. Catálogo Digital (Ler e Buscar Mangás)");
            System.out.println("2. Loja Física e Meus Pedidos");
            System.out.println("3. Alterar Minha Senha");
            System.out.println("0. Sair da Conta (Logout)");
            System.out.print("Escolha uma opção: ");

            String opcao = scanner.nextLine().trim();

            switch (opcao) {
                case "1" -> TelaConsultaCatalogo.executar(scanner, catalogoDigitalService, false);
                case "2" -> viewLoja.exibirMenuLoja(leitor.getId());
                case "3" -> viewLogin.realizarAlteracaoSenha();
                case "0" -> {
                    authService.logout();
                    System.out.println("[Info] Você saiu da sua conta.");
                }
                default -> System.out.println("[Aviso] Opção inválida.");
            }
        }
    }
}