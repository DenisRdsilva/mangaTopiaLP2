package repository;

import java.time.LocalDate;

import models.assinatura.Assinatura;
import models.assinatura.PlanoAssinatura;
import models.catalogo.Capitulo;
import models.catalogo.Manga;
import models.catalogo.VolumeFisico;
import models.usuario.Administrador;
import models.usuario.Leitor;
import repository.dados.UsuarioRepository;
import repository.dados.catalogo.CatalogoRepository;
import service.catalogo.CatalogoService;

public class SeederDados {

    public static void popularSeVazio(BancoDadosMemoria banco,
                                      UsuarioRepository usuarioRepo,
                                      CatalogoService catalogoDigitalService,
                                      CatalogoRepository catalogoFisicoRepo) {
        // 1. Usuários e Assinaturas
        if (banco.getUsuarios().isEmpty()) {
            try {
                PlanoAssinatura planoMensal = new PlanoAssinatura("PLN-MENSAL", "Plano Mensal Otaku", 1, 19.90);
                PlanoAssinatura planoTrimestral = new PlanoAssinatura("PLN-TRIM", "Plano Trimestral Shinobi", 3, 16.90);
                PlanoAssinatura planoAnual = new PlanoAssinatura("PLN-ANUAL", "Plano Anual Hokage", 12, 14.90);

                Administrador admin = new Administrador(
                        "ADM-00000001",
                        "Administrador MangaTopia",
                        "admin@mangatopia.com",
                        "admin123",
                        "MASTER-01",
                        10
                );
                usuarioRepo.salvar(admin);

                Leitor leitorMensal = new Leitor(
                        "LEI-10000001",
                        "Mariana Costa",
                        "mariana.mensal@email.com",
                        "123456",
                        LocalDate.of(1999, 9, 22)
                );
                usuarioRepo.salvar(leitorMensal);
                Assinatura assMensal = new Assinatura("ASS-001", leitorMensal.getId(), planoMensal);
                assMensal.ativar();
                banco.getAssinaturas().add(assMensal);

                Leitor leitorAnualMenor = new Leitor(
                        "LEI-10000002",
                        "Pedro Henrique",
                        "pedro.anual@email.com",
                        "123456",
                        LocalDate.of(2012, 3, 18)
                );
                usuarioRepo.salvar(leitorAnualMenor);
                Assinatura assAnual = new Assinatura("ASS-002", leitorAnualMenor.getId(), planoAnual);
                assAnual.ativar();
                banco.getAssinaturas().add(assAnual);

                Leitor leitorPendente = new Leitor(
                        "LEI-10000003",
                        "Lucas Almeida",
                        "lucas.pendente@email.com",
                        "123456",
                        LocalDate.of(2002, 5, 14)
                );
                usuarioRepo.salvar(leitorPendente);
                Assinatura assPendente = new Assinatura("ASS-003", leitorPendente.getId(), planoTrimestral);
                banco.getAssinaturas().add(assPendente);

            } catch (Exception e) {
                System.out.println("[Aviso Seeder Usuários] " + e.getMessage());
            }
        }

        // 2. Catálogo Digital (Mangás + Capítulos) e Catálogo Físico (Volumes)
        if (catalogoDigitalService != null && catalogoDigitalService.listarMangas().isEmpty()) {
            try {
                Manga onePiece = new Manga(
                        "MNG-005",
                        "One Piece",
                        "Eiichiro Oda",
                        "Aventura",
                        1997,
                        "Monkey D. Luffy zarpa em busca do lendario tesouro One Piece para se tornar o Rei dos Piratas."
                );
                catalogoDigitalService.cadastrarManga(onePiece);
                catalogoDigitalService.cadastrarCapitulo("MNG-005",
                        new Capitulo("CAP-01", "Romance Dawn", 1, "O inicio da jornada de Luffy e Shanks.", onePiece));
                catalogoDigitalService.cadastrarCapitulo("MNG-005",
                        new Capitulo("CAP-02", "Aquele Cara, Chapeu de Palha", 2, "Luffy conhece Koby e enfrenta Alvida.", onePiece));

                Manga jojo = new Manga(
                        "MNG-004",
                        "JoJo's Bizarre Adventure - Phantom Blood",
                        "Hirohiko Araki",
                        "Acao",
                        1987,
                        "A rivalidade secular entre Jonathan Joestar e Dio Brando na Inglaterra vitoriana."
                );
                catalogoDigitalService.cadastrarManga(jojo);
                catalogoDigitalService.cadastrarCapitulo("MNG-004",
                        new Capitulo("CAP-01", "Dio, o Invasor", 1, "Dio chega a mansao da familia Joestar.", jojo));

                Manga sakura = new Manga(
                        "MNG-003",
                        "Cardcaptor Sakura",
                        "CLAMP",
                        "Fantasia",
                        1996,
                        "Sakura Kinomoto acidentalmente liberta as cartas magicas Clow e precisa captura-las."
                );
                catalogoDigitalService.cadastrarManga(sakura);
                catalogoDigitalService.cadastrarCapitulo("MNG-003",
                        new Capitulo("CAP-01", "Sakura e o Livro Misterioso", 1, "O despertar de Keroberos.", sakura));

                Manga yugioh = new Manga(
                        "MNG-001",
                        "Yu-Gi-Oh!",
                        "Kazuki Takahashi",
                        "Aventura",
                        1996,
                        "Yugi Mutou resolve o Enigma do Milenio e desperta um alter ego mestre dos jogos."
                );
                catalogoDigitalService.cadastrarManga(yugioh);

                Manga pokemon = new Manga(
                        "MNG-002",
                        "Pokemon Red, Green & Blue",
                        "Hidenori Kusaka",
                        "Aventura",
                        1997,
                        "Red parte de Pallet Town para se tornar o campeao da Liga Pokemon."
                );
                catalogoDigitalService.cadastrarManga(pokemon);

                // Volumes Físicos da Loja (ligados aos mesmos mangás!)
                if (catalogoFisicoRepo != null && catalogoFisicoRepo.listarTodos().isEmpty()) {
                    catalogoFisicoRepo.adicionar(new VolumeFisico(
                            "VOL-YGO-01", yugioh, 34.90, 1, 280.0, "13.5 x 20.0 cm", 13));
                    catalogoFisicoRepo.adicionar(new VolumeFisico(
                            "VOL-PKM-01", pokemon, 39.90, 1, 310.0, "14.0 x 21.0 cm", 20));
                    catalogoFisicoRepo.adicionar(new VolumeFisico(
                            "VOL-SCC-01", sakura, 54.90, 1, 420.0, "15.0 x 21.0 cm", 8));
                    catalogoFisicoRepo.adicionar(new VolumeFisico(
                            "VOL-JBA-01", jojo, 49.90, 1, 450.0, "14.8 x 21.0 cm", 12));
                    catalogoFisicoRepo.adicionar(new VolumeFisico(
                            "VOL-OPC-01", onePiece, 36.90, 1, 260.0, "13.7 x 20.0 cm", 25));
                }

            } catch (Exception e) {
                System.out.println("[Aviso Seeder Catálogo] " + e.getMessage());
            }
        }
    }
}