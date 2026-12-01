package view.leitor;

import java.util.Scanner;

import models.usuario.Usuario;
import service.autenticacao.AutenticacaoService;
import service.catalogo.CatalogoService;
import service.leitura.LeituraService;
import view.ViewLogin;
import view.admin.catalogo.TelaConsultaCatalogo;
import view.leitor.leitura.TelaExplorarCatalogo;

public class ViewMenuLeitor {
    private final Scanner scanner;
    private final AutenticacaoService authService;
    private final CatalogoService catalogoDigitalService;
    private final LeituraService leituraService;
    private final ViewAssinaturaLeitor viewAssinatura;
    private final ViewLojaCarrinho viewLoja;
    private final ViewLogin viewLogin;

    public ViewMenuLeitor(Scanner scanner,
                          AutenticacaoService authService,
                          CatalogoService catalogoDigitalService,
                          LeituraService leituraService,
                          ViewAssinaturaLeitor viewAssinatura,
                          ViewLojaCarrinho viewLoja,
                          ViewLogin viewLogin) {
        this.scanner = scanner;
        this.authService = authService;
        this.catalogoDigitalService = catalogoDigitalService;
        this.leituraService = leituraService;
        this.viewAssinatura = viewAssinatura;
        this.viewLoja = viewLoja;
        this.viewLogin = viewLogin;
    }

    public void exibirMenu() {
        Usuario leitor = authService.getUsuarioLogado();

        while (authService.estaLogado()) {
            boolean assinaturaAtiva = viewAssinatura.temAssinaturaAtiva(leitor);

            System.out.println("\n==============================================");
            System.out.println("   MANGATOPIA - AREA DO LEITOR (" + leitor.getNome() + ")");
            System.out.println("   Assinatura: " + (assinaturaAtiva ? "[ATIVA]" : "[INATIVA - Assine na opcao 3]"));
            System.out.println("==============================================");
            System.out.println("1. Ler Mangas Online (Streaming)");
            System.out.println("2. Buscar no Catalogo (Titulo, Genero, Ano)");
            System.out.println("3. Minha Assinatura / Escolher Plano");
            System.out.println("4. Loja Fisica e Meus Pedidos");
            System.out.println("5. Alterar Minha Senha");
            System.out.println("0. Sair da Conta (Logout)");
            System.out.print("Escolha uma opcao: ");

            String opcao = scanner.nextLine().trim();

            switch (opcao) {
                case "1" -> TelaExplorarCatalogo.executar(
                        scanner, leitor, catalogoDigitalService, leituraService, assinaturaAtiva
                );
                case "2" -> TelaConsultaCatalogo.executar(
                        scanner, catalogoDigitalService, false
                );
                case "3" -> viewAssinatura.exibirMenuAssinatura(leitor);
                case "4" -> viewLoja.exibirMenuLoja(leitor.getId());
                case "5" -> viewLogin.realizarAlteracaoSenha();
                case "0" -> {
                    authService.logout();
                    System.out.println("[Info] Voce saiu da sua conta.");
                }
                default -> System.out.println("[Aviso] Opcao invalida.");
            }
        }
    }
}
// package view.leitor;

// import java.util.Scanner;

// import models.usuario.Usuario;
// import service.autenticacao.AutenticacaoService;
// import service.catalogo.CatalogoService;
// import view.ViewLogin;
// import view.admin.catalogo.TelaConsultaCatalogo;

// public class ViewMenuLeitor {
//     private final Scanner scanner;
//     private final AutenticacaoService authService;
//     private final CatalogoService catalogoDigitalService;
//     private final ViewAssinaturaLeitor viewAssinatura;
//     private final ViewLojaCarrinho viewLoja;
//     private final ViewLogin viewLogin;

//     public ViewMenuLeitor(Scanner scanner,
//                           AutenticacaoService authService,
//                           CatalogoService catalogoDigitalService,
//                           ViewAssinaturaLeitor viewAssinatura,
//                           ViewLojaCarrinho viewLoja,
//                           ViewLogin viewLogin) {
//         this.scanner = scanner;
//         this.authService = authService;
//         this.catalogoDigitalService = catalogoDigitalService;
//         this.viewAssinatura = viewAssinatura;
//         this.viewLoja = viewLoja;
//         this.viewLogin = viewLogin;
//     }

//     public void exibirMenu() {
//         Usuario leitor = authService.getUsuarioLogado();

//         while (authService.estaLogado()) {
//             boolean assinaturaAtiva = viewAssinatura.temAssinaturaAtiva(leitor);

//             System.out.println("\n==============================================");
//             System.out.println("   MANGATOPIA - PERFIL DE (" + leitor.getNome() + ")");
//             System.out.println("   Assinatura: " + (assinaturaAtiva ? "[ATIVA]" : "[INATIVA - Assine na opcao 2]"));
//             System.out.println("==============================================");
//             System.out.println("1. Buscar no Catalogo (Titulo, Genero, Ano)");
//             System.out.println("2. Minha Assinatura / Escolher Plano");
//             System.out.println("3. Loja Fisica e Meus Pedidos");
//             System.out.println("4. Alterar Minha Senha");
//             System.out.println("0. Sair da Conta (Logout)");
//             System.out.print("Escolha uma opcao: ");

//             String opcao = scanner.nextLine().trim();

//             switch (opcao) {
//                 case "1" -> TelaConsultaCatalogo.executar(
//                         scanner, catalogoDigitalService, false
//                 );
//                 case "2" -> viewAssinatura.exibirMenuAssinatura(leitor);
//                 case "3" -> viewLoja.exibirMenuLoja(leitor.getId());
//                 case "4" -> viewLogin.realizarAlteracaoSenha();
//                 case "0" -> {
//                     authService.logout();
//                     System.out.println("[Info] Voce saiu da sua conta.");
//                 }
//                 default -> System.out.println("[Aviso] Opcao invalida.");
//             }
//         }
//     }
// }