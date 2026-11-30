package view.admin.catalogo;

import java.util.Scanner;

import models.catalogo.Manga;
import models.catalogo.Capitulo;
import service.catalogo.CatalogoService;

public class TelaCapitulo {

    public static void executar(Scanner scanner, CatalogoService catalogoService) {

        System.out.println("\n===== CADASTRO DE CAPITULO =====");

        try {
            System.out.print("ID do manga: ");
            int idManga = Integer.parseInt(scanner.nextLine());

            Manga manga = catalogoService.consultarManga(idManga);

            System.out.println("\nManga selecionado: " + manga.getTitulo());

            System.out.print("ID do capitulo: ");
            int idCapitulo = Integer.parseInt(scanner.nextLine());

            System.out.print("Titulo do capitulo: ");
            String titulo = scanner.nextLine();

            System.out.print("Numero do capitulo: ");
            int numero = Integer.parseInt(scanner.nextLine());

            System.out.print("Descricao: ");
            String descricao = scanner.nextLine();

            Capitulo capitulo = new Capitulo(
                    idCapitulo,
                    titulo,
                    numero,
                    descricao,
                    manga
            );

            catalogoService.cadastrarCapitulo(idManga, capitulo);

            System.out.println("\nCapitulo cadastrado com sucesso!");

        } catch (NumberFormatException e) {
            System.out.println("Erro: os IDs e numero do capitulo devem ser numericos.");

        } catch (IllegalArgumentException e) {
            System.out.println("Erro no cadastro: " + e.getMessage());

        } catch (Exception e) {
            System.out.println("Nao foi possivel cadastrar o capitulo: "
                    + e.getMessage());
        }
    }
}