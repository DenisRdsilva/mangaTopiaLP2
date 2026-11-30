package view.admin.catalogo;

import java.util.Scanner;
import service.catalogo.CatalogoService;

public class MenuCatalogo {

    public static void exibir(Scanner scanner, CatalogoService catalogoService) {

        int opcao;

        do {
            System.out.println("\n===== MANGATOPIA =====");
            System.out.println("===== CATALOGO DIGITAL =====");
            System.out.println("1. Cadastrar manga");
            System.out.println("2. Cadastrar capitulo");
            System.out.println("3. Consultar catalogo");
            System.out.println("0. Voltar");
            System.out.print("Escolha uma opcao: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine());

                switch (opcao) {
                    case 1:
                        TelaMangas.executar(scanner, catalogoService);
                        break;

                    case 2:
                        TelaCapitulo.executar(scanner, catalogoService);
                        break;

                    case 3:
                        TelaConsultaCatalogo.executar(scanner, catalogoService);
                        break;

                    case 0:
                        System.out.println("Retornando ao menu anterior...");
                        break;

                    default:
                        System.out.println("Opcao invalida!");
                }

            } catch (NumberFormatException e) {
                System.out.println("Digite uma opcao numerica.");
                opcao = -1;
            }

        } while (opcao != 0);
    }
}