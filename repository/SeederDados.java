package repository;

import java.time.LocalDate;

import models.assinatura.Assinatura;
import models.assinatura.PlanoAssinatura;
import models.catalogo.Capitulo;
import models.catalogo.Manga;
import models.catalogo.VolumeFisico;
import models.promocao.CupomAssinante;
import models.promocao.CupomFreteGratis;
import models.usuario.Administrador;
import models.usuario.Leitor;
import repository.dados.UsuarioRepository;
import repository.dados.catalogo.CatalogoRepository;
import service.catalogo.CatalogoService;

public class SeederDados {

    public static void popularSeVazio(BancoDadosMemoria banco,
                                      UsuarioRepository usuarioRepo,
                                      CatalogoService catalogoDigitalService,
                                      CatalogoRepository catalogoRepo) {
        // 1. Usuários (Admin + Membros do Grupo como Leitores) e Assinaturas
        if (banco.getUsuarios().isEmpty()) {
            try {
                PlanoAssinatura planoMensal = new PlanoAssinatura("PLN-MENSAL", "Plano Mensal Otaku", 1, 19.90);
                PlanoAssinatura planoTrimestral = new PlanoAssinatura("PLN-TRIM", "Plano Trimestral Shinobi", 3, 16.90);
                PlanoAssinatura planoAnual = new PlanoAssinatura("PLN-ANUAL", "Plano Anual Hokage", 12, 14.90);

                // Administrador Geral
                Administrador admin = new Administrador(
                        "ADM-00000001",
                        "Administrador MangaTopia",
                        "admin@mangatopia.com",
                        "admin123",
                        "MASTER-01",
                        10
                );
                usuarioRepo.salvar(admin);

                // Cliente 1: Dênis (Assinatura Anual Ativa - 12 meses -> 20% no ASSINANTEVIP)
                Leitor denis = new Leitor(
                        "LEI-10000001",
                        "Denis",
                        "denis@email.com",
                        "123456",
                        LocalDate.of(1998, 4, 15)
                );
                usuarioRepo.salvar(denis);
                Assinatura assDenis = new Assinatura("ASS-001", denis.getId(), planoAnual);
                assDenis.ativar();
                banco.getAssinaturas().add(assDenis);

                // Cliente 2: Flávio (Assinatura Mensal Ativa - 1 mês -> 2% no ASSINANTEVIP)
                Leitor flavio = new Leitor(
                        "LEI-10000002",
                        "Flavio",
                        "flavio@email.com",
                        "123456",
                        LocalDate.of(1999, 7, 20)
                );
                usuarioRepo.salvar(flavio);
                Assinatura assFlavio = new Assinatura("ASS-002", flavio.getId(), planoMensal);
                assFlavio.ativar();
                banco.getAssinaturas().add(assFlavio);

                // Cliente 3: Sintia (Assinatura Trimestral Ativa - 3 meses -> 6% no ASSINANTEVIP)
                Leitor sintia = new Leitor(
                        "LEI-10000003",
                        "Sintia",
                        "sintia@email.com",
                        "123456",
                        LocalDate.of(2000, 11, 8)
                );
                usuarioRepo.salvar(sintia);
                Assinatura assSintia = new Assinatura("ASS-003", sintia.getId(), planoTrimestral);
                assSintia.ativar();
                banco.getAssinaturas().add(assSintia);

                // Cliente 4: Gabriel (Assinatura Pendente)
                Leitor gabriel = new Leitor(
                        "LEI-10000004",
                        "Gabriel",
                        "gabriel@email.com",
                        "123456",
                        LocalDate.of(2001, 2, 12)
                );
                usuarioRepo.salvar(gabriel);
                Assinatura assGabriel = new Assinatura("ASS-004", gabriel.getId(), planoMensal);
                banco.getAssinaturas().add(assGabriel);

                // Cliente 5: Victor (Sem assinatura inicial)
                Leitor victor = new Leitor(
                        "LEI-10000005",
                        "Victor",
                        "victor@email.com",
                        "123456",
                        LocalDate.of(1997, 9, 30)
                );
                usuarioRepo.salvar(victor);

            } catch (Exception e) {
                System.out.println("[Aviso Seeder Usuarios] " + e.getMessage());
            }
        }

        // 2. Cupons Promocionais na Memória
        if (banco.getCupons().isEmpty()) {
            banco.getCupons().add(new CupomAssinante(
                    "ASSINANTEVIP",
                    "Desconto progressivo de 2% por mes de assinatura ativa (ate 20%)",
                    LocalDate.now().plusYears(1)
            ));
            banco.getCupons().add(new CupomFreteGratis(
                    "FRETEGRATIS",
                    "Frete gratis para compras fisicas a partir de R$ 100,00",
                    LocalDate.now().plusYears(1),
                    100.00
            ));
            banco.getCupons().add(new CupomFreteGratis(
                    "FRETE50",
                    "Frete gratis promocional para compras a partir de R$ 50,00",
                    LocalDate.now().plusMonths(6),
                    50.00
            ));
        }

        // 3. Catálogo Digital (10 Mangás + Capítulos em TODOS) e Volumes Físicos da Loja
        if (catalogoDigitalService != null && catalogoDigitalService.listarMangas().isEmpty()) {
            try {
                // 01 - Yu-Gi-Oh!
                Manga yugioh = new Manga(
                        "MNG-001",
                        "Yu-Gi-Oh!",
                        "Kazuki Takahashi",
                        "Aventura",
                        1996,
                        "Yugi Mutou resolve o Enigma do Milenio e desperta um alter ego mestre dos jogos."
                );
                catalogoDigitalService.cadastrarManga(yugioh);
                catalogoDigitalService.cadastrarCapitulo("MNG-001",
                        new Capitulo("CAP-01", "O Enigma dos Deuses", 1, "Yugi monta o Enigma do Milenio.", yugioh));
                catalogoDigitalService.cadastrarCapitulo("MNG-001",
                        new Capitulo("CAP-02", "O Jogo das Trevas", 2, "O primeiro duelo contra Seto Kaiba.", yugioh));

                // 02 - Pokemon Red, Green & Blue
                Manga pokemon = new Manga(
                        "MNG-002",
                        "Pokemon Red, Green & Blue",
                        "Hidenori Kusaka",
                        "Aventura",
                        1997,
                        "Red parte de Pallet Town para se tornar o campeao da Liga Pokemon."
                );
                catalogoDigitalService.cadastrarManga(pokemon);
                catalogoDigitalService.cadastrarCapitulo("MNG-002",
                        new Capitulo("CAP-01", "Vs. Mew", 1, "Red encontra o misterioso Pokemon Mew na floresta.", pokemon));
                catalogoDigitalService.cadastrarCapitulo("MNG-002",
                        new Capitulo("CAP-02", "Vs. Machoke", 2, "O encontro com Blue e o Professor Carvalho.", pokemon));

                // 03 - Cardcaptor Sakura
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
                        new Capitulo("CAP-01", "Sakura e o Livro Misterioso", 1, "O despertar de Keroberos e a carta Vento.", sakura));
                catalogoDigitalService.cadastrarCapitulo("MNG-003",
                        new Capitulo("CAP-02", "A Melhor Amiga de Sakura", 2, "Tomoyo descobre o segredo de Sakura.", sakura));

                // 04 - JoJo's Bizarre Adventure - Phantom Blood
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
                catalogoDigitalService.cadastrarCapitulo("MNG-004",
                        new Capitulo("CAP-02", "A Mascara de Pedra", 2, "O segredo sombrio da reliquia asteca.", jojo));

                // 05 - One Piece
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

                // 06 - Naruto
                Manga naruto = new Manga(
                        "MNG-006",
                        "Naruto",
                        "Masashi Kishimoto",
                        "Acao",
                        1999,
                        "Naruto Uzumaki busca o reconhecimento da Vila da Folha e sonha em se tornar Hokage."
                );
                catalogoDigitalService.cadastrarManga(naruto);
                catalogoDigitalService.cadastrarCapitulo("MNG-006",
                        new Capitulo("CAP-01", "Uzumaki Naruto!", 1, "Naruto rouba o pergaminho proibido e aprende o Jutsu Multiplos Clones.", naruto));
                catalogoDigitalService.cadastrarCapitulo("MNG-006",
                        new Capitulo("CAP-02", "Meu Nome e Konohamaru!", 2, "Naruto conhece o neto do Terceiro Hokage.", naruto));

                // 07 - Neon Genesis Evangelion
                Manga evangelion = new Manga(
                        "MNG-007",
                        "Neon Genesis Evangelion",
                        "Yoshiyuki Sadamoto",
                        "Ficcao Cientifica",
                        1994,
                        "Shinji Ikari e recrutado pela NERV para pilotar o EVA-01 contra os misteriosos Anjos."
                );
                catalogoDigitalService.cadastrarManga(evangelion);
                catalogoDigitalService.cadastrarCapitulo("MNG-007",
                        new Capitulo("CAP-01", "Ataque do Anjo", 1, "Shinji chega a Tokyo-3 durante o ataque de Sachiel.", evangelion));
                catalogoDigitalService.cadastrarCapitulo("MNG-007",
                        new Capitulo("CAP-02", "Reuniao", 2, "Shinji reencontra seu pai Gendo Ikari.", evangelion));

                // 08 - Jigoku Shoujo (Hell Girl)
                Manga jigokuShoujo = new Manga(
                        "MNG-008",
                        "Jigoku Shoujo",
                        "Miyuki Eto",
                        "Sobrenatural",
                        2005,
                        "A meia-noite, o site Correio do Inferno permite que Ai Enma vingue aqueles que sofrem."
                );
                catalogoDigitalService.cadastrarManga(jigokuShoujo);
                catalogoDigitalService.cadastrarCapitulo("MNG-008",
                        new Capitulo("CAP-01", "Alem do Crepusculo", 1, "O primeiro pacto com o boneco de palha de Ai Enma.", jigokuShoujo));
                catalogoDigitalService.cadastrarCapitulo("MNG-008",
                        new Capitulo("CAP-02", "A Garota Atormentada", 2, "O preco de enviar uma alma ao inferno.", jigokuShoujo));

                // 09 - Demon Slayer (Kimetsu no Yaiba)
                Manga demonSlayer = new Manga(
                        "MNG-009",
                        "Demon Slayer: Kimetsu no Yaiba",
                        "Koyoharu Gotouge",
                        "Acao",
                        2016,
                        "Tanjiro Kamado torna-se um cacador de onis para vingar sua familia e curar sua irma Nezuko."
                );
                catalogoDigitalService.cadastrarManga(demonSlayer);
                catalogoDigitalService.cadastrarCapitulo("MNG-009",
                        new Capitulo("CAP-01", "Crueldade", 1, "Tanjiro retorna para casa e encontra Nezuko transformada em oni.", demonSlayer));
                catalogoDigitalService.cadastrarCapitulo("MNG-009",
                        new Capitulo("CAP-02", "O Estranho", 2, "Giyu Tomioka testa a determinacao dos irmaos Kamado.", demonSlayer));

                // 10 - Attack on Titan (Shingeki no Kyojin)
                Manga attackOnTitan = new Manga(
                        "MNG-010",
                        "Attack on Titan",
                        "Hajime Isayama",
                        "Fantasia Sombria",
                        2009,
                        "A humanidade vive cercada por muralhas gigantes para se proteger dos Titas devoradores de humanos."
                );
                catalogoDigitalService.cadastrarManga(attackOnTitan);
                catalogoDigitalService.cadastrarCapitulo("MNG-010",
                        new Capitulo("CAP-01", "Para Voce, 2000 Anos no Futuro", 1, "O Tita Colossal rompe a Muralha Maria em Shiganshina.", attackOnTitan));
                catalogoDigitalService.cadastrarCapitulo("MNG-010",
                        new Capitulo("CAP-02", "Naquele Dia", 2, "Eren Yeager jura exterminar todos os Titas.", attackOnTitan));

                // Volumes Físicos na Loja (todos os 10 títulos disponíveis)
                if (catalogoRepo != null && catalogoRepo.listarTodos().isEmpty()) {
                    catalogoRepo.adicionar(new VolumeFisico(
                            "VOL-YGO-01", yugioh, 34.90, 1, 280.0, "13.5 x 20.0 cm", 13));
                    catalogoRepo.adicionar(new VolumeFisico(
                            "VOL-PKM-01", pokemon, 39.90, 1, 310.0, "14.0 x 21.0 cm", 20));
                    catalogoRepo.adicionar(new VolumeFisico(
                            "VOL-SCC-01", sakura, 54.90, 1, 420.0, "15.0 x 21.0 cm", 8));
                    catalogoRepo.adicionar(new VolumeFisico(
                            "VOL-JBA-01", jojo, 49.90, 1, 450.0, "14.8 x 21.0 cm", 12));
                    catalogoRepo.adicionar(new VolumeFisico(
                            "VOL-OPC-01", onePiece, 36.90, 1, 260.0, "13.7 x 20.0 cm", 25));
                    catalogoRepo.adicionar(new VolumeFisico(
                            "VOL-NAR-01", naruto, 34.90, 1, 270.0, "13.7 x 20.0 cm", 30));
                    catalogoRepo.adicionar(new VolumeFisico(
                            "VOL-EVA-01", evangelion, 44.90, 1, 320.0, "14.0 x 21.0 cm", 15));
                    catalogoRepo.adicionar(new VolumeFisico(
                            "VOL-JGS-01", jigokuShoujo, 38.90, 1, 290.0, "13.5 x 20.0 cm", 10));
                    catalogoRepo.adicionar(new VolumeFisico(
                            "VOL-KNY-01", demonSlayer, 37.90, 1, 265.0, "13.7 x 20.0 cm", 22));
                    catalogoRepo.adicionar(new VolumeFisico(
                            "VOL-SNK-01", attackOnTitan, 42.90, 1, 330.0, "14.0 x 21.0 cm", 18));
                }

            } catch (Exception e) {
                System.out.println("[Aviso Seeder Catalogo] " + e.getMessage());
            }
        }
    }
}