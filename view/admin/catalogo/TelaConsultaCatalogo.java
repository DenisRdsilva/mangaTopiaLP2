package view.admin.catalogo;

import java.util.List;
import java.util.Scanner;

import models.catalogo.Manga;
import models.catalogo.Capitulo;
import service.catalogo.CatalogoService;

public class TelaConsultaCatalogo {

    // Menu de consulta
    public static void executar(Scanner scanner,
                               CatalogoService catalogoService) {

        int opcao;

        do {
            System.out.println("\n===== CONSULTAR CATALOGO =====");
            System.out.println("1. Listar todos os mangas");
            System.out.println("2. Buscar por titulo");
            System.out.println("3. Buscar por genero");
            System.out.println("4. Buscar por sinopse");
            System.out.println("5. Buscar por ano");
            System.out.println("6. Consultar por ID");
            System.out.println("0. Voltar");
            System.out.print("Escolha: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine());

                switch (opcao) {

                    case 1:
                        listarMangas(scanner, catalogoService);
                        break;

                    case 2:
                        buscarPorTitulo(scanner, catalogoService);
                        break;

                    case 3:
                        buscarPorGenero(scanner, catalogoService);
                        break;

                    case 4:
                        buscarPorSinopse(scanner, catalogoService);
                        break;

                    case 5:
                        buscarPorAno(scanner, catalogoService);
                        break;

                    case 6:
                        consultarPorID(scanner, catalogoService);
                        break;

                    case 0:
                        System.out.println("Voltando...");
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


    // Listar todos os mangas
    private static void listarMangas(Scanner scanner,
                                    CatalogoService catalogoService) {

        List<Manga> mangas = catalogoService.listarMangas();

        exibirResultados(scanner, catalogoService, mangas);
    }


    // Buscar por titulo
    private static void buscarPorTitulo(Scanner scanner,
                                      CatalogoService catalogoService) {

        System.out.print("Digite o titulo: ");
        String titulo = scanner.nextLine();

        List<Manga> mangas =
                catalogoService.consultarPorTitulo(titulo);

        exibirResultados(scanner, catalogoService, mangas);
    }


    // Buscar por genero
    private static void buscarPorGenero(Scanner scanner,
                                       CatalogoService catalogoService) {

        System.out.print("Digite o genero: ");
        String genero = scanner.nextLine();

        List<Manga> mangas =
                catalogoService.consultarPorGenero(genero);

        exibirResultados(scanner, catalogoService, mangas);
    }


    // Buscar por sinopse
    private static void buscarPorSinopse(Scanner scanner,
                                        CatalogoService catalogoService) {

        System.out.print("Digite uma palavra da sinopse: ");
        String sinopse = scanner.nextLine();

        List<Manga> mangas =
                catalogoService.consultarPorSinopse(sinopse);

        exibirResultados(scanner, catalogoService, mangas);
    }


    // Buscar por ano
    private static void buscarPorAno(Scanner scanner,
                                    CatalogoService catalogoService) {

        System.out.print("Digite o ano de lancamento: ");
        int ano = Integer.parseInt(scanner.nextLine());

        List<Manga> mangas =
                catalogoService.consultarPorAno(ano);

        exibirResultados(scanner, catalogoService, mangas);
    }


    // Consultar por ID
    private static void consultarPorID(Scanner scanner,
                                      CatalogoService catalogoService) {

        System.out.print("Digite o ID do manga: ");
        int id = Integer.parseInt(scanner.nextLine());

        Manga manga = catalogoService.consultarManga(id);

        exibirDetalhes(scanner, catalogoService, manga);
    }


    // Exibir resultados de uma pesquisa
    private static void exibirResultados(Scanner scanner,
                                        CatalogoService catalogoService,
                                        List<Manga> mangas) {

        if (mangas == null || mangas.isEmpty()) {
            System.out.println("\nNenhum manga encontrado.");
            return;
        }

        System.out.println("\n===== RESULTADOS =====");

        for (Manga manga : mangas) {
            System.out.println("-------------------------");
            System.out.println("ID: " + manga.getId());
            System.out.println("Titulo: " + manga.getTitulo());
            System.out.println("Autor: " + manga.getAutor());
            System.out.println("Genero: " + manga.getGenero());
            System.out.println("Ano: " + manga.getAnoLancamento());
        }

        System.out.println("-------------------------");

        System.out.print("Digite o ID do manga para ver detalhes "
                + "ou 0 para voltar: ");

        try {
            int id = Integer.parseInt(scanner.nextLine());

            if (id != 0) {
                Manga manga = catalogoService.consultarManga(id);

                exibirDetalhes(scanner, catalogoService, manga);
            }

        } catch (NumberFormatException e) {
            System.out.println("ID invalido.");

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }


    // Exibir detalhes de um manga
    private static void exibirDetalhes(Scanner scanner,
                                      CatalogoService catalogoService,
                                      Manga manga) {

        int opcao;

        do {
            System.out.println("\n===== DETALHES DO MANGA =====");
            System.out.println("ID: " + manga.getId());
            System.out.println("Titulo: " + manga.getTitulo());
            System.out.println("Autor: " + manga.getAutor());
            System.out.println("Genero: " + manga.getGenero());
            System.out.println("Ano: " + manga.getAnoLancamento());
            System.out.println("Sinopse: " + manga.getSinopse());
            System.out.println("Quantidade de capitulos: "
                    + manga.getCapitulos().size());

            System.out.println("\n1. Listar capitulos");
            System.out.println("2. Editar manga");
            System.out.println("3. Remover manga");
            System.out.println("0. Voltar");
            System.out.print("Escolha: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine());

                switch (opcao) {

                    case 1:
                        listarCapitulos(scanner, catalogoService, manga);
                        break;

                    case 2:
                        editarManga(scanner, catalogoService, manga);
                        manga = catalogoService.consultarManga(manga.getId());
                        break;

                    case 3:
                        removerManga(scanner, catalogoService, manga);
                        opcao = 0;
                        break;

                    case 0:
                        break;

                    default:
                        System.out.println("Opcao invalida!");
                }

            } catch (NumberFormatException e) {
                System.out.println("Digite uma opcao numerica.");
                opcao = -1;

            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
                opcao = -1;
            }

        } while (opcao != 0);
    }


    // Listar capitulos de um manga
    private static void listarCapitulos(Scanner scanner,
                                       CatalogoService catalogoService,
                                       Manga manga) {

        List<Capitulo> capitulos =
                catalogoService.listarCapitulos(manga.getId());

        if (capitulos == null || capitulos.isEmpty()) {
            System.out.println("\nEsse manga ainda nao possui capitulos.");
            return;
        }

        System.out.println("\n===== CAPITULOS =====");

        for (Capitulo capitulo : capitulos) {
            System.out.println("-------------------------");
            System.out.println("ID: " + capitulo.getId());
            System.out.println("Numero: " + capitulo.getNumero());
            System.out.println("Titulo: " + capitulo.getTitulo());
        }

        System.out.println("-------------------------");

        System.out.print("Digite o ID do capitulo para ver detalhes "
                + "ou 0 para voltar: ");

        try {
            int idCapitulo = Integer.parseInt(scanner.nextLine());

            if (idCapitulo != 0) {

                Capitulo capitulo = catalogoService.consultarCapitulo(
                        manga.getId(), idCapitulo
                );

                exibirDetalhesCapitulo(
                        scanner, catalogoService, manga, capitulo
                );
            }

        } catch (NumberFormatException e) {
            System.out.println("ID invalido.");

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }


    // Exibir detalhes do capitulo
    private static void exibirDetalhesCapitulo(Scanner scanner,
                                              CatalogoService catalogoService,
                                              Manga manga,
                                              Capitulo capitulo) {

        System.out.println("\n===== DETALHES DO CAPITULO =====");
        System.out.println("ID: " + capitulo.getId());
        System.out.println("Numero: " + capitulo.getNumero());
        System.out.println("Titulo: " + capitulo.getTitulo());
        System.out.println("Descricao: " + capitulo.getDescricao());

        System.out.println("\n1. Editar capitulo");
        System.out.println("2. Remover capitulo");
        System.out.println("0. Voltar");
        System.out.print("Escolha: ");

        try {
            int opcao = Integer.parseInt(scanner.nextLine());

            switch (opcao) {

                case 1:
                    editarCapitulo(scanner, catalogoService, manga, capitulo);
                    break;

                case 2:
                    removerCapitulo(scanner, catalogoService, manga, capitulo);
                    break;

                case 0:
                    break;

                default:
                    System.out.println("Opcao invalida!");
            }

        } catch (NumberFormatException e) {
            System.out.println("Digite uma opcao numerica.");

        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }


    // Editar manga
    private static void editarManga(Scanner scanner,
                                   CatalogoService catalogoService,
                                   Manga manga) {

        System.out.println("\n===== EDITAR MANGA =====");
        System.out.println("Pressione Enter para manter o dado atual.");

        System.out.print("Titulo [" + manga.getTitulo() + "]: ");
        String titulo = scanner.nextLine();

        if (titulo.isBlank()) {
            titulo = manga.getTitulo();
        }

        System.out.print("Autor [" + manga.getAutor() + "]: ");
        String autor = scanner.nextLine();

        if (autor.isBlank()) {
            autor = manga.getAutor();
        }

        System.out.print("Genero [" + manga.getGenero() + "]: ");
        String genero = scanner.nextLine();

        if (genero.isBlank()) {
            genero = manga.getGenero();
        }

        System.out.print("Ano [" + manga.getAnoLancamento() + "]: ");
        String entradaAno = scanner.nextLine();

        int ano = entradaAno.isBlank()
                ? manga.getAnoLancamento()
                : Integer.parseInt(entradaAno);

        System.out.print("Sinopse [" + manga.getSinopse() + "]: ");
        String sinopse = scanner.nextLine();

        if (sinopse.isBlank()) {
            sinopse = manga.getSinopse();
        }

        catalogoService.editarManga(
                manga.getId(),
                titulo,
                autor,
                genero,
                ano,
                sinopse
        );

        System.out.println("\nManga atualizado com sucesso!");
    }


    // Remover manga
    private static void removerManga(Scanner scanner,
                                    CatalogoService catalogoService,
                                    Manga manga) {

        System.out.print("\nDeseja realmente remover esse manga? (S/N): ");
        String confirmacao = scanner.nextLine();

        if (confirmacao.equalsIgnoreCase("S")) {

            catalogoService.removerManga(manga.getId());

            System.out.println("Manga removido com sucesso!");

        } else {
            System.out.println("Remocao cancelada.");
        }
    }


    // Editar capitulo
    private static void editarCapitulo(Scanner scanner,
                                      CatalogoService catalogoService,
                                      Manga manga,
                                      Capitulo capitulo) {

        System.out.println("\n===== EDITAR CAPITULO =====");
        System.out.println("Pressione Enter para manter o dado atual.");

        System.out.print("Titulo [" + capitulo.getTitulo() + "]: ");
        String titulo = scanner.nextLine();

        if (titulo.isBlank()) {
            titulo = capitulo.getTitulo();
        }

        System.out.print("Numero [" + capitulo.getNumero() + "]: ");
        String entradaNumero = scanner.nextLine();

        int numero = entradaNumero.isBlank()
                ? capitulo.getNumero()
                : Integer.parseInt(entradaNumero);

        System.out.print("Descricao [" + capitulo.getDescricao() + "]: ");
        String descricao = scanner.nextLine();

        if (descricao.isBlank()) {
            descricao = capitulo.getDescricao();
        }

        catalogoService.editarCapitulo(
                manga.getId(),
                capitulo.getId(),
                titulo,
                numero,
                descricao
        );

        System.out.println("\nCapitulo atualizado com sucesso!");
    }


    // Remover capitulo
    private static void removerCapitulo(Scanner scanner,
                                       CatalogoService catalogoService,
                                       Manga manga,
                                       Capitulo capitulo) {

        System.out.print("\nDeseja realmente remover esse capitulo? (S/N): ");
        String confirmacao = scanner.nextLine();

        if (confirmacao.equalsIgnoreCase("S")) {

            catalogoService.removerCapitulo(
                    manga.getId(),
                    capitulo.getId()
            );

            System.out.println("Capitulo removido com sucesso!");

        } else {
            System.out.println("Remocao cancelada.");
        }
    }
}