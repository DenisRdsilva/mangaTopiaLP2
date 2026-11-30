package view.admin.catalogo;

import java.util.Scanner;

import models.catalogo.Capitulo;
import models.catalogo.Manga;
import service.catalogo.CatalogoService;

public class TelaCapitulo {

    public static void executar(Scanner scanner, CatalogoService catalogoService) {

        System.out.println("\n===== CADASTRO DE CAPITULO =====");

        try {
            System.out.print("ID do manga: ");
            String idManga = scanner.nextLine().trim();

            Manga manga = catalogoService.consultarManga(idManga);

            System.out.println("\nManga selecionado: " + manga.getTitulo());

            System.out.print("ID do capitulo (ex: CAP-01): ");
            String idCapitulo = scanner.nextLine().trim();

            System.out.print("Titulo do capitulo: ");
            String titulo = scanner.nextLine();

            System.out.print("Numero do capitulo: ");
            int numero = Integer.parseInt(scanner.nextLine().trim());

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
            System.out.println("Erro: o numero do capitulo deve ser numerico.");

        } catch (IllegalArgumentException e) {
            System.out.println("Erro no cadastro: " + e.getMessage());

        } catch (Exception e) {
            System.out.println("Nao foi possivel cadastrar o capitulo: "
                    + e.getMessage());
        }
    }
}