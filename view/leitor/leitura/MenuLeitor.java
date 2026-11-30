package view.leitor.leitura;

import java.util.Scanner;

import models.usuario.Usuario;
import service.catalogo.CatalogoService;
import service.leitura.LeituraService;

public class MenuLeitor {

    public static void exibir(
            Scanner scanner,
            Usuario usuario,
            LeituraService leituraService,
            CatalogoService catalogoService, 
            boolean assinaturaAtiva) {

        int opcao;

        do {
            System.out.println("\n===== MANGATOPIA =====");
            System.out.println("===== AREA DO LEITOR =====");
            System.out.println("1. Continuar lendo");
            System.out.println("2. Explorar catalogo");
            System.out.println("3. Minha biblioteca");
            System.out.println("0. Voltar");
            System.out.print("Escolha uma opcao: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine());

                switch (opcao) {

                    case 1:
                        TelaContinuarLeitura.executar(
                                scanner, usuario, leituraService,
                                assinaturaAtiva);
                        break;

                    case 2:
                        TelaExplorarCatalogo.executar(
                                scanner, usuario, catalogoService, leituraService,
                                assinaturaAtiva);
                        break;

                    case 3:
                        TelaContinuarLeitura.exibirBiblioteca(
                                scanner, usuario, leituraService);
                        break;

                    case 0:
                        System.out.println(
                                "Retornando ao menu anterior...");
                        break;

                    default:
                        System.out.println(
                                "Opcao invalida!");
                }

            } catch (NumberFormatException e) {
                System.out.println(
                        "Digite uma opcao numerica.");
                opcao = -1;
            }

        } while (opcao != 0);
    }
}