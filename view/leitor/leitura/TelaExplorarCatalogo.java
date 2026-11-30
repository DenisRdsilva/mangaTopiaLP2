package view.leitor.leitura;

import java.util.List;
import java.util.Scanner;

import models.catalogo.Capitulo;
import models.catalogo.CapituloDigital;
import models.catalogo.Manga;
import models.leitura.ProgressoLeitura;
import models.usuario.Usuario;
import service.catalogo.CatalogoService;
import service.leitura.LeituraService;

public class TelaExplorarCatalogo {

    public static void executar(
            Scanner scanner,
            Usuario usuario,
            CatalogoService catalogoService,
            LeituraService leituraService,
            boolean assinaturaAtiva) {

        List<Manga> mangas = catalogoService.listarMangas();

        if (mangas.isEmpty()) {
            System.out.println(
                    "\nNenhum manga cadastrado.");
            return;
        }

        System.out.println("\n===== EXPLORAR CATALOGO =====");

        for (int i = 0; i < mangas.size(); i++) {

            Manga manga = mangas.get(i);

            System.out.println("\n" + (i + 1) + ". "
                    + manga.getTitulo());

            System.out.println("Genero: "
                    + manga.getGenero());

            System.out.println("Autor: "
                    + manga.getAutor());
        }

        System.out.println("\n0. Voltar");
        System.out.print("Escolha um manga: ");

        try {
            int opcao = Integer.parseInt(scanner.nextLine());

            if (opcao == 0) {
                return;
            }

            if (opcao < 1 || opcao > mangas.size()) {
                System.out.println("Opcao invalida!");
                return;
            }

            Manga mangaSelecionado =
                    mangas.get(opcao - 1);

            selecionarCapitulo(
                    scanner,
                    usuario,
                    mangaSelecionado,
                    leituraService,
                    assinaturaAtiva);

        } catch (NumberFormatException e) {
            System.out.println(
                    "Digite uma opcao numerica.");
        }
    }

    private static void selecionarCapitulo(
            Scanner scanner,
            Usuario usuario,
            Manga manga,
            LeituraService leituraService,
            boolean assinaturaAtiva) {

        List<Capitulo> capitulos =
                manga.getCapitulos();

        System.out.println("\n===== "
                + manga.getTitulo() + " =====");

        if (capitulos.isEmpty()) {
            System.out.println(
                    "Este manga ainda nao possui capitulos.");
            return;
        }

        for (int i = 0; i < capitulos.size(); i++) {

            Capitulo capitulo = capitulos.get(i);

            System.out.println("\n" + (i + 1)
                    + ". Capitulo " + capitulo.getNumero());

            System.out.println("Titulo: "
                    + capitulo.getTitulo());
        }

        System.out.println("\n0. Voltar");
        System.out.print("Escolha um capitulo: ");

        try {
            int opcao = Integer.parseInt(scanner.nextLine());

            if (opcao == 0) {
                return;
            }

            if (opcao < 1 || opcao > capitulos.size()) {
                System.out.println("Opcao invalida!");
                return;
            }

            Capitulo selecionado =
                    capitulos.get(opcao - 1);

            if (!(selecionado instanceof CapituloDigital)) {
                System.out.println(
                        "Este capitulo nao possui formato digital.");
                return;
            }

            CapituloDigital capituloDigital =
                    (CapituloDigital) selecionado;

            ProgressoLeitura progresso =
                    leituraService.iniciarLeitura(
                            usuario,
                            manga,
                            capituloDigital,
                            assinaturaAtiva);

            TelaLeitura.executar(
                    scanner,
                    progresso,
                    leituraService);

        } catch (NumberFormatException e) {
            System.out.println(
                    "Digite uma opcao numerica.");

        } catch (IllegalArgumentException e) {
            System.out.println(
                    "Nao foi possivel iniciar a leitura: "
                    + e.getMessage());
        }
    }
}