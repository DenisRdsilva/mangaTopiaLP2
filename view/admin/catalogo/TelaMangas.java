package view.admin.catalogo;

import java.util.Scanner;

import models.catalogo.Manga;
import service.catalogo.CatalogoService;

public class TelaMangas {

    public static void executar(Scanner scanner, CatalogoService catalogoService) {

        System.out.println("\n===== CADASTRO DE MANGA =====");

        try {
            System.out.print("ID do manga: ");
            int id = Integer.parseInt(scanner.nextLine());

            System.out.print("Titulo: ");
            String titulo = scanner.nextLine();

            System.out.print("Autor: ");
            String autor = scanner.nextLine();

            System.out.print("Genero: ");
            String genero = scanner.nextLine();

            System.out.print("Ano de lancamento: ");
            int ano = Integer.parseInt(scanner.nextLine());

            System.out.print("Sinopse: ");
            String sinopse = scanner.nextLine();

            Manga manga = new Manga(
                    id,
                    titulo,
                    autor,
                    genero,
                    ano,
                    sinopse
            );

            catalogoService.cadastrarManga(manga);

            System.out.println("\nManga cadastrado com sucesso!");

        } catch (NumberFormatException e) {
            System.out.println("Erro: ID e ano devem ser numericos.");

        } catch (IllegalArgumentException e) {
            System.out.println("Erro no cadastro: " + e.getMessage());

        } catch (Exception e) {
            System.out.println("Nao foi possivel cadastrar o manga: "
                    + e.getMessage());
        }
    }
}