package view;

public package view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import exception.MangaTopiaException;
import models.enums.PerfilUsuario;
import models.usuario.Leitor;
import models.usuario.Usuario;
import service.autenticacao.AutenticacaoService;

public class ViewLogin {
    private final Scanner scanner;
    private final AutenticacaoService authService;
    private final DateTimeFormatter fmtData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ViewLogin(Scanner scanner, AutenticacaoService authService) {
        this.scanner = scanner;
        this.authService = authService;
    }

    /**
     * Exibe a tela inicial de login/cadastro e retorna o Usuario autenticado
     * (ou null caso o usuário escolha encerrar o sistema).
     */
    public Usuario exibirTelaAcesso() {
        while (!authService.estaLogado()) {
            System.out.println("\n==============================================");
            System.out.println("       MANGATOPIA - STREAM & STORE            ");
            System.out.println("==============================================");
            System.out.println("1. Entrar (Login)");
            System.out.println("2. Criar Conta de Leitor");
            System.out.println("0. Sair do Sistema");
            System.out.print("Escolha uma opção: ");

            String opcao = scanner.nextLine().trim();

            switch (opcao) {
                case "1" -> realizarLogin();
                case "2" -> realizarCadastroLeitor();
                case "0" -> {
                    return null;
                }
                default -> System.out.println("[Aviso] Opção inválida.");
            }
        }
        return authService.getUsuarioLogado();
    }

    private void realizarLogin() {
        System.out.println("\n--- LOGIN ---");
        System.out.print("E-mail: ");
        String email = scanner.nextLine().trim();

        System.out.print("Senha: ");
        String senha = scanner.nextLine().trim();

        try {
            Usuario usuario = authService.login(email, senha);
            System.out.printf("\n[SUCESSO] Bem-vindo(a), %s! (Perfil: %s)\n",
                    usuario.getNome(), usuario.getPerfil());
        } catch (MangaTopiaException e) {
            System.out.println("\n[FALHA NO LOGIN]: " + e.getMessage());
        }
    }

    private void realizarCadastroLeitor() {
        System.out.println("\n--- CADASTRO DE NOVO LEITOR ---");
        System.out.print("Nome completo: ");
        String nome = scanner.nextLine().trim();

        System.out.print("E-mail: ");
        String email = scanner.nextLine().trim();

        System.out.print("Senha: ");
        String senha = scanner.nextLine().trim();

        System.out.print("Data de nascimento (dd/MM/yyyy): ");
        String dataStr = scanner.nextLine().trim();

        try {
            LocalDate dataNascimento = LocalDate.parse(dataStr, fmtData);
            Leitor novoLeitor = authService.cadastrarLeitor(nome, email, senha, dataNascimento);
            System.out.println("\n[SUCESSO] Conta criada! ID: " + novoLeitor.getId());
            System.out.println("Faça login para acessar a plataforma.");
        } catch (DateTimeParseException e) {
            System.out.println("\n[ERRO]: Data inválida. Use o formato dia/mês/ano (ex: 15/08/2004).");
        } catch (MangaTopiaException | IllegalArgumentException e) {
            System.out.println("\n[ERRO NO CADASTRO]: " + e.getMessage());
        }
    }

    public void realizarAlteracaoSenha() {
        System.out.println("\n--- ALTERAR SENHA ---");
        System.out.print("Senha atual: ");
        String atual = scanner.nextLine().trim();

        System.out.print("Nova senha: ");
        String nova = scanner.nextLine().trim();

        try {
            authService.alterarSenha(atual, nova);
            System.out.println("[SUCESSO] Senha alterada!");
        } catch (MangaTopiaException | IllegalArgumentException e) {
            System.out.println("[ERRO]: " + e.getMessage());
        }
    }

    public boolean isAdministradorLogado() {
        return authService.estaLogado()
                && authService.getUsuarioLogado().getPerfil() == PerfilUsuario.ADMINISTRADOR;
    }
} {
    
}
