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
import view.leitor.GeradorHtml;

public class TelaExplorarCatalogo {

    public static void executar(
            Scanner scanner,
            Usuario usuario,
            CatalogoService catalogoService,
            LeituraService leituraService,
            boolean assinaturaAtiva) {

        List<Manga> mangas = catalogoService.listarMangas();

        if (mangas.isEmpty()) {
            System.out.println("\nNenhum manga cadastrado.");
            return;
        }

        System.out.println("\n===== EXPLORAR CATALOGO =====");

        for (int i = 0; i < mangas.size(); i++) {
            Manga manga = mangas.get(i);
            String seloVisual = GeradorHtml.temEdicaoVisual(manga.getId())
                    ? " [EDICAO ILUSTRADA - LEITOR VISUAL]"
                    : "";

            System.out.println("\n" + (i + 1) + ". " + manga.getTitulo() + seloVisual);
            System.out.println("   Genero: " + manga.getGenero() + " | Autor: " + manga.getAutor());
        }

        System.out.println("\n0. Voltar");
        System.out.print("Escolha um manga: ");

        try {
            int opcao = Integer.parseInt(scanner.nextLine().trim());

            if (opcao == 0) {
                return;
            }

            if (opcao < 1 || opcao > mangas.size()) {
                System.out.println("Opcao invalida!");
                return;
            }

            Manga mangaSelecionado = mangas.get(opcao - 1);

            selecionarCapitulo(
                    scanner,
                    usuario,
                    mangaSelecionado,
                    leituraService,
                    assinaturaAtiva);

        } catch (NumberFormatException e) {
            System.out.println("Digite uma opcao numerica.");
        }
    }

    private static void selecionarCapitulo(
            Scanner scanner,
            Usuario usuario,
            Manga manga,
            LeituraService leituraService,
            boolean assinaturaAtiva) {

        List<Capitulo> capitulos = manga.getCapitulos();

        System.out.println("\n===== " + manga.getTitulo() + " =====");

        if (capitulos.isEmpty()) {
            System.out.println("Este manga ainda nao possui capitulos.");
            return;
        }

        for (int i = 0; i < capitulos.size(); i++) {
            Capitulo capitulo = capitulos.get(i);

            System.out.println("\n" + (i + 1) + ". Capitulo " + capitulo.getNumero());
            System.out.println("   Titulo: " + capitulo.getTitulo());
        }

        System.out.println("\n0. Voltar");
        System.out.print("Escolha um capitulo: ");

        try {
            int opcao = Integer.parseInt(scanner.nextLine().trim());

            if (opcao == 0) {
                return;
            }

            if (opcao < 1 || opcao > capitulos.size()) {
                System.out.println("Opcao invalida!");
                return;
            }

            // REGRA DE NEGÓCIO: Bloqueia leitura se o leitor não tiver assinatura ATIVA
            if (!assinaturaAtiva) {
                System.out.println("\n=======================================================");
                System.out.println("[ACESSO BLOQUEADO] Voce nao possui uma assinatura ATIVA!");
                System.out.println("Para ler este capitulo, volte ao Menu do Leitor e");
                System.out.println("contrate ou ative um plano de assinatura.");
                System.out.println("=======================================================");
                System.out.println("Pressione Enter para voltar...");
                scanner.nextLine();
                return;
            }

            Capitulo selecionado = capitulos.get(opcao - 1);

            // Se tiver edição ilustrada (ex.: Pokémon MNG-002), abre o leitor visual HTML no navegador
            if (GeradorHtml.temEdicaoVisual(manga.getId())) {
                System.out.println("\n[LEITOR VISUAL] Abrindo capa ilustrada e leitor no navegador...");
                GeradorHtml.abrirLeitorNoNavegador(manga, selecionado);
            }

            // Se for CapituloDigital, registra o progresso de leitura no serviço
            if (selecionado instanceof CapituloDigital capituloDigital) {
                ProgressoLeitura progresso = leituraService.iniciarLeitura(
                        usuario,
                        manga,
                        capituloDigital,
                        assinaturaAtiva);

                TelaLeitura.executar(
                        scanner,
                        progresso,
                        leituraService);
            } else {
                // Caso seja Capitulo padrão cadastrado no Seeder, exibe a leitura no terminal
                System.out.println("\n===== LENDO: " + manga.getTitulo() + " - Cap. " + selecionado.getNumero() + " =====");
                System.out.println("Titulo: " + selecionado.getTitulo());
                System.out.println("Resumo: " + selecionado.getDescricao());
                System.out.println("\nPressione Enter para encerrar a leitura...");
                scanner.nextLine();
            }

        } catch (NumberFormatException e) {
            System.out.println("Digite uma opcao numerica.");
        } catch (Exception e) {
            System.out.println("Nao foi possivel iniciar a leitura: " + e.getMessage());
        }
    }
}