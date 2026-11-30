package view.leitor.leitura;

import java.util.List;
import java.util.Scanner;

import models.usuario.Usuario;
import models.leitura.ProgressoLeitura;
import service.leitura.LeituraService;

public class TelaContinuarLeitura {

    public static void executar(
            Scanner scanner,
            Usuario usuario,
            LeituraService leituraService,
            boolean assinaturaAtiva) {

        if (!assinaturaAtiva) {
            System.out.println(
                    "\nUma assinatura ativa e necessaria para ler.");
            return;
        }

        List<ProgressoLeitura> progressos =
                leituraService.listarLeiturasEmAndamento(usuario);

        if (progressos.isEmpty()) {
            System.out.println(
                    "\nVoce ainda nao iniciou nenhuma leitura.");
            return;
        }

        System.out.println("\n===== CONTINUAR LENDO =====");

        for (int i = 0; i < progressos.size(); i++) {

            ProgressoLeitura progresso = progressos.get(i);

            System.out.println("\n" + (i + 1) + ". "
                    + progresso.getManga().getTitulo());

            System.out.println("Capitulo: "
                    + progresso.getCapitulo().getNumero());

            System.out.println("Pagina: "
                    + progresso.getPaginaAtual());
        }

        System.out.println("\n0. Voltar");
        System.out.print("Escolha um manga: ");

        try {
            int opcao = Integer.parseInt(scanner.nextLine());

            if (opcao == 0) {
                return;
            }

            if (opcao < 1 || opcao > progressos.size()) {
                System.out.println("Opcao invalida!");
                return;
            }

            ProgressoLeitura selecionado =
                    progressos.get(opcao - 1);

            TelaLeitura.executar(
                    scanner,
                    selecionado,
                    leituraService);

        } catch (NumberFormatException e) {
            System.out.println(
                    "Digite uma opcao numerica.");
        }
    }

    public static void exibirBiblioteca(
            Scanner scanner,
            Usuario usuario,
            LeituraService leituraService) {

        List<ProgressoLeitura> biblioteca =
                leituraService.listarBiblioteca(usuario);

        System.out.println("\n===== MINHA BIBLIOTECA =====");

        if (biblioteca.isEmpty()) {
            System.out.println(
                    "Sua biblioteca de leitura esta vazia.");
            return;
        }

        for (ProgressoLeitura progresso : biblioteca) {

            System.out.println("\nManga: "
                    + progresso.getManga().getTitulo());

            System.out.println("Capitulo: "
                    + progresso.getCapitulo().getNumero());

            System.out.println("Pagina: "
                    + progresso.getPaginaAtual());

            System.out.println("Status: "
                    + (progresso.isConcluido()
                    ? "Capitulo concluido"
                    : "Em andamento"));
        }

        System.out.println("\nPressione Enter para voltar.");
        scanner.nextLine();
    }
}
