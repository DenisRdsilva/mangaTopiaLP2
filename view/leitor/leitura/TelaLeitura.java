package view.leitor.leitura;

import java.util.List;
import java.util.Scanner;

import models.leitura.ProgressoLeitura;
import service.leitura.LeituraService;

public class TelaLeitura {

    public static void executar(
            Scanner scanner,
            ProgressoLeitura progresso,
            LeituraService leituraService) {

        if (progresso == null) {
            System.out.println(
                    "Progresso de leitura nao encontrado.");
            return;
        }

        List<String> paginas =
                progresso.getCapitulo().getPaginas();

        if (paginas == null || paginas.isEmpty()) {
            System.out.println(
                    "Este capitulo nao possui paginas.");
            return;
        }

        int pagina = progresso.getPaginaAtual();

        if (pagina < 1 || pagina > paginas.size()) {
            pagina = 1;
        }

        boolean sair = false;

        while (!sair) {

            System.out.println("\n===== MANGATOPIA =====");
            System.out.println("===== LEITURA ONLINE =====");

            System.out.println("Manga: "
                    + progresso.getManga().getTitulo());

            System.out.println("Capitulo: "
                    + progresso.getCapitulo().getNumero()
                    + " - "
                    + progresso.getCapitulo().getTitulo());

            System.out.println("\nPagina "
                    + pagina + " de " + paginas.size());

            System.out.println("\n"
                    + paginas.get(pagina - 1));

            System.out.println("\n1. Pagina anterior");
            System.out.println("2. Proxima pagina");
            System.out.println("3. Salvar e sair");
            System.out.println("4. Voltar ao catalogo");
            System.out.print("Escolha uma opcao: ");

            try {
                int opcao = Integer.parseInt(scanner.nextLine());

                switch (opcao) {

                    case 1:

                        if (pagina > 1) {
                            pagina--;

                            leituraService.salvarProgresso(
                                    progresso, pagina);
                        } else {
                            System.out.println(
                                    "Voce esta na primeira pagina.");
                        }

                        break;

                    case 2:

                        if (pagina < paginas.size()) {

                            pagina++;

                            leituraService.salvarProgresso(
                                    progresso, pagina);

                        } else {

                            leituraService.concluirCapitulo(
                                    progresso);

                            System.out.println(
                                    "\nCapitulo concluido!");

                            sair = true;
                        }

                        break;

                    case 3:

                        leituraService.salvarProgresso(
                                progresso, pagina);

                        System.out.println(
                                "\nProgresso salvo!");

                        sair = true;

                        break;

                    case 4:

                        leituraService.salvarProgresso(
                                progresso, pagina);

                        sair = true;

                        break;

                    default:
                        System.out.println(
                                "Opcao invalida!");
                }

            } catch (NumberFormatException e) {
                System.out.println(
                        "Digite uma opcao numerica.");
            }
        }
    }
}
