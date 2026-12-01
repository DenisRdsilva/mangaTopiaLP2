package view.leitor;

import java.util.List;
import java.util.Scanner;
import java.util.UUID;

import models.assinatura.Assinatura;
import models.assinatura.PlanoAssinatura;
import models.enums.EstadoAssinatura;
import models.usuario.Usuario;
import repository.BancoDadosMemoria;

public class ViewAssinaturaLeitor {

    private final Scanner scanner;
    private final BancoDadosMemoria banco;

    // Planos disponíveis na plataforma
    private final List<PlanoAssinatura> planosDisponiveis = List.of(
            new PlanoAssinatura("PLN-MENSAL", "Plano Mensal Otaku", 1, 19.90),
            new PlanoAssinatura("PLN-TRIM", "Plano Trimestral Shinobi", 3, 16.90),
            new PlanoAssinatura("PLN-ANUAL", "Plano Anual Hokage", 12, 14.90)
    );

    public ViewAssinaturaLeitor(Scanner scanner, BancoDadosMemoria banco) {
        this.scanner = scanner;
        this.banco = banco;
    }

    // Verifica se o usuário logado tem alguma assinatura ATIVA (atualiza expiração antes)
    public boolean temAssinaturaAtiva(Usuario usuario) {
        return buscarAssinaturaDoUsuario(usuario)
                .map(ass -> {
                    ass.verificarExpiracao();
                    return ass.getEstado() == EstadoAssinatura.ATIVA;
                })
                .orElse(false);
    }

    public void exibirMenuAssinatura(Usuario usuario) {
        while (true) {
            System.out.println("\n==============================================");
            System.out.println("          MINHA ASSINATURA MANGATOPIA         ");
            System.out.println("==============================================");

            Assinatura atual = buscarAssinaturaDoUsuario(usuario).orElse(null);

            if (atual == null) {
                System.out.println("Status atual: NENHUMA ASSINATURA CONTRATADA");
            } else {
                atual.verificarExpiracao();
                System.out.println("Plano atual : " + atual.getPlano().getNome());
                System.out.println("Status      : " + atual.getEstado());
                if (atual.getDataFim() != null) {
                    System.out.println("Valido ate  : " + atual.getDataFim());
                }
            }

            System.out.println("\n1. Contratar / Escolher Novo Plano");
            if (atual != null && (atual.getEstado() == EstadoAssinatura.PENDENTE
                    || atual.getEstado() == EstadoAssinatura.SUSPENSA)) {
                System.out.println("2. Ativar Assinatura Pendente/Suspensa");
            }
            System.out.println("0. Voltar");
            System.out.print("Escolha uma opcao: ");

            String opcao = scanner.nextLine().trim();

            switch (opcao) {
                case "1" -> contratarNovoPlano(usuario, atual);
                case "2" -> {
                    if (atual != null && (atual.getEstado() == EstadoAssinatura.PENDENTE
                            || atual.getEstado() == EstadoAssinatura.SUSPENSA)) {
                        try {
                            atual.ativar();
                            System.out.println("\n[Sucesso] Assinatura ativada! Valida ate " + atual.getDataFim());
                        } catch (Exception e) {
                            System.out.println("[Erro] " + e.getMessage());
                        }
                    } else {
                        System.out.println("[Aviso] Opcao invalida.");
                    }
                }
                case "0" -> {
                    return;
                }
                default -> System.out.println("[Aviso] Opcao invalida.");
            }
        }
    }

    private void contratarNovoPlano(Usuario usuario, Assinatura assinaturaExistente) {
        System.out.println("\n----- ESCOLHA SEU PLANO DE LEITURA -----");
        for (int i = 0; i < planosDisponiveis.size(); i++) {
            PlanoAssinatura p = planosDisponiveis.get(i);
            System.out.printf("%d. %s | Duracao: %d mes(es) | R$ %.2f/mes (Total: R$ %.2f)%n",
                    (i + 1), p.getNome(), p.getDuracaoMeses(), p.getValorMensal(), p.calcularValorTotal());
        }
        System.out.println("0. Cancelar");
        System.out.print("Digite o numero do plano: ");

        try {
            int escolha = Integer.parseInt(scanner.nextLine().trim());
            if (escolha == 0) return;

            if (escolha < 1 || escolha > planosDisponiveis.size()) {
                System.out.println("[Aviso] Plano invalido.");
                return;
            }

            PlanoAssinatura planoEscolhido = planosDisponiveis.get(escolha - 1);

            System.out.printf("Confirmar contratacao do '%s' por R$ %.2f? (S/N): ",
                    planoEscolhido.getNome(), planoEscolhido.calcularValorTotal());
            if (!scanner.nextLine().trim().equalsIgnoreCase("S")) {
                System.out.println("[Info] Contratacao cancelada.");
                return;
            }

            // Encerra assinatura anterior se existir
            if (assinaturaExistente != null
                    && assinaturaExistente.getEstado() != EstadoAssinatura.CANCELADA
                    && assinaturaExistente.getEstado() != EstadoAssinatura.EXPIRADA) {
                assinaturaExistente.cancelar();
            }

            String idAss = "ASS-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
            Assinatura nova = new Assinatura(idAss, usuario.getId(), planoEscolhido);
            nova.ativar(); // Já ativa na contratação para liberar a leitura imediata
            banco.getAssinaturas().add(nova);

            System.out.println("\n[Sucesso] Parabens! Plano '" + planoEscolhido.getNome() + "' ATIVO!");
            System.out.println("Acesso ao streaming liberado ate: " + nova.getDataFim());

        } catch (NumberFormatException e) {
            System.out.println("[Aviso] Digite um numero valido.");
        } catch (Exception e) {
            System.out.println("[Erro] Nao foi possivel concluir a assinatura: " + e.getMessage());
        }
    }

    private java.util.Optional<Assinatura> buscarAssinaturaDoUsuario(Usuario usuario) {
        // Pega a assinatura mais recente do usuário
        List<Assinatura> todas = banco.getAssinaturas();
        for (int i = todas.size() - 1; i >= 0; i--) {
            Assinatura a = todas.get(i);
            if (a.getUsuarioID().equalsIgnoreCase(usuario.getId())
                    && a.getEstado() != EstadoAssinatura.CANCELADA) {
                return java.util.Optional.of(a);
            }
        }
        return java.util.Optional.empty();
    }
}