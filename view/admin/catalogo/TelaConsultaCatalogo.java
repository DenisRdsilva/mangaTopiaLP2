package view.admin.catalogo;

import java.util.List;
import java.util.Scanner;
import models.catalogo.Capitulo;
import models.catalogo.Manga;
import service.catalogo.CatalogoService;
import view.leitor.GeradorHtml;


public class TelaConsultaCatalogo {

    // Sobrecarga para manter compatibilidade com chamadas antigas (assume Admin)
    public static void executar(Scanner scanner, CatalogoService catalogoService) {
        executar(scanner, catalogoService, true);
    }

    // Menu de consulta (isAdmin = true libera edição/remoção; false libera leitura)
    public static void executar(Scanner scanner,
                               CatalogoService catalogoService,
                               boolean isAdmin) {

        int opcao;

        do {
            System.out.println("\n===== CONSULTAR CATALOGO DIGITAL =====");
            System.out.println("1. Listar todos os mangas");
            System.out.println("2. Buscar por titulo");
            System.out.println("3. Buscar por genero");
            System.out.println("4. Buscar por sinopse");
            System.out.println("5. Buscar por ano");
            System.out.println("6. Consultar por ID");
            System.out.println("0. Voltar");
            System.out.print("Escolha: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine().trim());

                switch (opcao) {
                    case 1 -> listarMangas(scanner, catalogoService, isAdmin);
                    case 2 -> buscarPorTitulo(scanner, catalogoService, isAdmin);
                    case 3 -> buscarPorGenero(scanner, catalogoService, isAdmin);
                    case 4 -> buscarPorSinopse(scanner, catalogoService, isAdmin);
                    case 5 -> buscarPorAno(scanner, catalogoService, isAdmin);
                    case 6 -> consultarPorID(scanner, catalogoService, isAdmin);
                    case 0 -> System.out.println("Voltando...");
                    default -> System.out.println("Opcao invalida!");
                }

            } catch (NumberFormatException e) {
                System.out.println("Digite uma opcao numerica.");
                opcao = -1;
            }

        } while (opcao != 0);
    }

    private static void listarMangas(Scanner scanner, CatalogoService catalogoService, boolean isAdmin) {
        exibirResultados(scanner, catalogoService, catalogoService.listarMangas(), isAdmin);
    }

    private static void buscarPorTitulo(Scanner scanner, CatalogoService catalogoService, boolean isAdmin) {
        System.out.print("Digite o titulo: ");
        String titulo = scanner.nextLine();
        exibirResultados(scanner, catalogoService, catalogoService.consultarPorTitulo(titulo), isAdmin);
    }

    private static void buscarPorGenero(Scanner scanner, CatalogoService catalogoService, boolean isAdmin) {
        System.out.print("Digite o genero: ");
        String genero = scanner.nextLine();
        exibirResultados(scanner, catalogoService, catalogoService.consultarPorGenero(genero), isAdmin);
    }

    private static void buscarPorSinopse(Scanner scanner, CatalogoService catalogoService, boolean isAdmin) {
        System.out.print("Digite uma palavra da sinopse: ");
        String sinopse = scanner.nextLine();
        exibirResultados(scanner, catalogoService, catalogoService.consultarPorSinopse(sinopse), isAdmin);
    }

    private static void buscarPorAno(Scanner scanner, CatalogoService catalogoService, boolean isAdmin) {
        System.out.print("Digite o ano de lancamento: ");
        int ano = Integer.parseInt(scanner.nextLine().trim());
        exibirResultados(scanner, catalogoService, catalogoService.consultarPorAno(ano), isAdmin);
    }

    private static void consultarPorID(Scanner scanner, CatalogoService catalogoService, boolean isAdmin) {
        System.out.print("Digite o ID do manga: ");
        String id = scanner.nextLine().trim();
        Manga manga = catalogoService.consultarManga(id);
        exibirDetalhes(scanner, catalogoService, manga, isAdmin);
    }

    private static void exibirResultados(Scanner scanner,
                                         CatalogoService catalogoService,
                                         List<Manga> mangas,
                                         boolean isAdmin) {

        if (mangas == null || mangas.isEmpty()) {
            System.out.println("\nNenhum manga encontrado.");
            return;
        }

        System.out.println("\n===== RESULTADOS =====");
        for (Manga manga : mangas) {
            String selo = GeradorHtml.temEdicaoVisual(manga.getId())
                    ? " [EDICAO ILUSTRADA - LEITOR VISUAL]"
                    : "";
            System.out.println("-------------------------");
            System.out.println("ID: " + manga.getId() + selo);
            System.out.println("Titulo: " + manga.getTitulo());
            System.out.println("Autor: " + manga.getAutor());
            System.out.println("Genero: " + manga.getGenero());
            System.out.println("Ano: " + manga.getAnoLancamento());
        }
        System.out.println("-------------------------");

        System.out.print("Digite o ID do manga para ver detalhes ou 0 para voltar: ");

        try {
            String id = scanner.nextLine().trim();

            if (!id.isEmpty() && !id.equals("0")) {
                Manga manga = catalogoService.consultarManga(id);
                exibirDetalhes(scanner, catalogoService, manga, isAdmin);
            }
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void exibirDetalhes(Scanner scanner,
                                       CatalogoService catalogoService,
                                       Manga manga,
                                       boolean isAdmin) {

        int opcao;

        do {
            String selo = GeradorHtml.temEdicaoVisual(manga.getId())
                    ? " [EDICAO ILUSTRADA - LEITOR VISUAL]"
                    : "";
            System.out.println("\n===== DETALHES DO MANGA =====");
            System.out.println("ID: " + manga.getId() + selo);
            System.out.println("Titulo: " + manga.getTitulo());
            System.out.println("Autor: " + manga.getAutor());
            System.out.println("Genero: " + manga.getGenero());
            System.out.println("Ano: " + manga.getAnoLancamento());
            System.out.println("Sinopse: " + manga.getSinopse());
            System.out.println("Quantidade de capitulos: " + manga.getCapitulos().size());

            System.out.println("\n1. Listar capitulos");
            if (isAdmin) {
                System.out.println("2. Editar manga");
                System.out.println("3. Remover manga");
            }
            System.out.println("0. Voltar");
            System.out.print("Escolha: ");

            try {
                opcao = Integer.parseInt(scanner.nextLine().trim());

                if (opcao == 1) {
                    listarCapitulos(scanner, catalogoService, manga, isAdmin);
                } else if (isAdmin && opcao == 2) {
                    editarManga(scanner, catalogoService, manga);
                    manga = catalogoService.consultarManga(manga.getId());
                } else if (isAdmin && opcao == 3) {
                    removerManga(scanner, catalogoService, manga);
                    opcao = 0;
                } else if (opcao != 0) {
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

    private static void listarCapitulos(Scanner scanner,
                                        CatalogoService catalogoService,
                                        Manga manga,
                                        boolean isAdmin) {

        List<Capitulo> capitulos = catalogoService.listarCapitulos(manga.getId());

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

        System.out.print("Digite o ID do capitulo para "
                + (isAdmin ? "gerenciar" : "ler") + " ou 0 para voltar: ");

        try {
            String idCapitulo = scanner.nextLine().trim();

            if (!idCapitulo.isEmpty() && !idCapitulo.equals("0")) {
                Capitulo capitulo = catalogoService.consultarCapitulo(manga.getId(), idCapitulo);
                exibirDetalhesCapitulo(scanner, catalogoService, manga, capitulo, isAdmin);
            }
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void exibirDetalhesCapitulo(Scanner scanner,
                                               CatalogoService catalogoService,
                                               Manga manga,
                                               Capitulo capitulo,
                                               boolean isAdmin) {

        System.out.println("\n===== DETALHES DO CAPITULO =====");
        System.out.println("ID: " + capitulo.getId());
        System.out.println("Numero: " + capitulo.getNumero());
        System.out.println("Titulo: " + capitulo.getTitulo());
        System.out.println("Descricao: " + capitulo.getDescricao());

        if (!isAdmin) {
            System.out.println("\n[STREAMING] Exibindo paginas do capitulo #" + capitulo.getNumero() + "...");

            if (GeradorHtml.temEdicaoVisual(manga.getId())) {
                System.out.println("[LEITOR VISUAL] Abrindo capa ilustrada e paginas no navegador...");
                GeradorHtml.abrirLeitorNoNavegador(manga, capitulo);
            }

            System.out.println("Pressione Enter para voltar.");
            scanner.nextLine();
            return;
        }

        System.out.println("\n1. Editar capitulo");
        System.out.println("2. Remover capitulo");
        System.out.println("0. Voltar");
        System.out.print("Escolha: ");

        try {
            int opcao = Integer.parseInt(scanner.nextLine().trim());

            switch (opcao) {
                case 1 -> editarCapitulo(scanner, catalogoService, manga, capitulo);
                case 2 -> removerCapitulo(scanner, catalogoService, manga, capitulo);
                case 0 -> {}
                default -> System.out.println("Opcao invalida!");
            }
        } catch (NumberFormatException e) {
            System.out.println("Digite uma opcao numerica.");
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void editarManga(Scanner scanner, CatalogoService catalogoService, Manga manga) {
        System.out.println("\n===== EDITAR MANGA =====");
        System.out.println("Pressione Enter para manter o dado atual.");

        System.out.print("Titulo [" + manga.getTitulo() + "]: ");
        String titulo = scanner.nextLine();
        if (titulo.isBlank()) titulo = manga.getTitulo();

        System.out.print("Autor [" + manga.getAutor() + "]: ");
        String autor = scanner.nextLine();
        if (autor.isBlank()) autor = manga.getAutor();

        System.out.print("Genero [" + manga.getGenero() + "]: ");
        String genero = scanner.nextLine();
        if (genero.isBlank()) genero = manga.getGenero();

        System.out.print("Ano [" + manga.getAnoLancamento() + "]: ");
        String entradaAno = scanner.nextLine();
        int ano = entradaAno.isBlank() ? manga.getAnoLancamento() : Integer.parseInt(entradaAno);

        System.out.print("Sinopse [" + manga.getSinopse() + "]: ");
        String sinopse = scanner.nextLine();
        if (sinopse.isBlank()) sinopse = manga.getSinopse();

        catalogoService.editarManga(manga.getId(), titulo, autor, genero, ano, sinopse);
        System.out.println("\nManga atualizado com sucesso!");
    }

    private static void removerManga(Scanner scanner, CatalogoService catalogoService, Manga manga) {
        System.out.print("\nDeseja realmente remover esse manga? (S/N): ");
        if (scanner.nextLine().equalsIgnoreCase("S")) {
            catalogoService.removerManga(manga.getId());
            System.out.println("Manga removido com sucesso!");
        } else {
            System.out.println("Remocao cancelada.");
        }
    }

    private static void editarCapitulo(Scanner scanner, CatalogoService catalogoService, Manga manga, Capitulo capitulo) {
        System.out.println("\n===== EDITAR CAPITULO =====");
        System.out.println("Pressione Enter para manter o dado atual.");

        System.out.print("Titulo [" + capitulo.getTitulo() + "]: ");
        String titulo = scanner.nextLine();
        if (titulo.isBlank()) titulo = capitulo.getTitulo();

        System.out.print("Numero [" + capitulo.getNumero() + "]: ");
        String entradaNumero = scanner.nextLine();
        int numero = entradaNumero.isBlank() ? capitulo.getNumero() : Integer.parseInt(entradaNumero);

        System.out.print("Descricao [" + capitulo.getDescricao() + "]: ");
        String descricao = scanner.nextLine();
        if (descricao.isBlank()) descricao = capitulo.getDescricao();

        catalogoService.editarCapitulo(manga.getId(), capitulo.getId(), titulo, numero, descricao);
        System.out.println("\nCapitulo atualizado com sucesso!");
    }

    private static void removerCapitulo(Scanner scanner, CatalogoService catalogoService, Manga manga, Capitulo capitulo) {
        System.out.print("\nDeseja realmente remover esse capitulo? (S/N): ");
        if (scanner.nextLine().equalsIgnoreCase("S")) {
            catalogoService.removerCapitulo(manga.getId(), capitulo.getId());
            System.out.println("Capitulo removido com sucesso!");
        } else {
            System.out.println("Remocao cancelada.");
        }
    }
}