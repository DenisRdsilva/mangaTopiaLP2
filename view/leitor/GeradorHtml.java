package view.leitor;

import java.awt.Desktop;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import models.catalogo.Capitulo;
import models.catalogo.CapituloDigital;
import models.catalogo.Manga;

public class GeradorHtml {

    // Mapa de capas por ID do Mangá (Edição 1 de Pokémon)
    private static final Map<String, String> CAPAS_POR_MANGA = Map.of(
            "MNG-002", "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcShySGVQ1wq_AeqyZnqZ1qJzclbDmHRtI57VrG8S7QUSw&s=10"
    );

    public static boolean temEdicaoVisual(String idManga) {
        if (idManga == null) return false;
        return CAPAS_POR_MANGA.containsKey(idManga.trim().toUpperCase());
    }

    public static void abrirLeitorNoNavegador(Manga manga, Capitulo capitulo) {
        if (!temEdicaoVisual(manga.getId())) {
            return;
        }

        try {
            List<String> paginas;
            if (capitulo instanceof CapituloDigital cd && cd.getPaginas() != null && !cd.getPaginas().isEmpty()) {
                paginas = cd.getPaginas();
            } else {
                paginas = List.of(
                        "Pagina 1 — " + capitulo.getTitulo() + "\n\n" + manga.getSinopse(),
                        "Pagina 2 — A aventura continua! Os personagens enfrentam um novo desafio decisivo neste capitulo.",
                        "Pagina 3 — Fim do Capitulo " + capitulo.getNumero() + ". Continue acompanhando no MangaTopia!"
                );
            }

            StringBuilder paginasJs = new StringBuilder("[");
            for (int i = 0; i < paginas.size(); i++) {
                String textoEscapado = paginas.get(i)
                        .replace("\\", "\\\\")
                        .replace("\"", "\\\"")
                        .replace("\n", "\\n");
                paginasJs.append("\"").append(textoEscapado).append("\"");
                if (i < paginas.size() - 1) paginasJs.append(",");
            }
            paginasJs.append("]");

            String urlCapa = CAPAS_POR_MANGA.get(manga.getId().trim().toUpperCase());

            String html = """
                <!DOCTYPE html>
                <html lang="pt-BR">
                <head>
                    <meta charset="UTF-8">
                    <title>MangaTopia Reader - %s</title>
                    <style>
                        body { font-family: 'Segoe UI', sans-serif; margin: 0; background: #121218; color: #f1f1f1; transition: 0.3s; }
                        body.light { background: #f4f4f8; color: #1a1a24; }
                        header { background: #1e1e2a; padding: 15px 30px; display: flex; justify-content: space-between; align-items: center; border-bottom: 2px solid #ff4757; }
                        body.light header { background: #ffffff; }
                        .brand { font-size: 1.4rem; font-weight: bold; color: #ff4757; }
                        .container { max-width: 960px; margin: 30px auto; display: flex; gap: 30px; padding: 0 20px; }
                        .capa-box { width: 260px; flex-shrink: 0; text-align: center; }
                        .capa-box img { width: 100%%; border-radius: 10px; box-shadow: 0 8px 20px rgba(0,0,0,0.5); border: 2px solid #ff4757; }
                        .badge-edicao { display: inline-block; margin-top: 8px; background: #ff4757; color: #fff; padding: 3px 10px; border-radius: 12px; font-size: 0.8rem; font-weight: bold; }
                        .leitor-box { flex: 1; background: #1c1c26; padding: 25px; border-radius: 12px; display: flex; flex-direction: column; justify-content: space-between; min-height: 420px; }
                        body.light .leitor-box { background: #ffffff; box-shadow: 0 4px 15px rgba(0,0,0,0.1); }
                        .pagina-conteudo { font-size: 1.15rem; line-height: 1.7; white-space: pre-line; margin: 20px 0; }
                        .controles { display: flex; justify-content: space-between; align-items: center; border-top: 1px solid #333; padding-top: 15px; }
                        button { background: #ff4757; color: white; border: none; padding: 10px 18px; border-radius: 6px; cursor: pointer; font-weight: bold; }
                        button:hover { background: #e84118; }
                        button:disabled { background: #555; cursor: not-allowed; }
                        .btn-sec { background: #2f3542; }
                    </style>
                </head>
                <body>
                    <header>
                        <div class="brand">MangaTopia Reader</div>
                        <div>
                            <button class="btn-sec" onclick="alternarTema()">Alternar Tema</button>
                        </div>
                    </header>
                    <div class="container">
                        <div class="capa-box">
                            <img src="%s" alt="Capa %s" onerror="this.src='https://placehold.co/300x440/1e1e2f/ff4757?text=MangaTopia'">
                            <span class="badge-edicao">Edição 01</span>
                            <h3>%s</h3>
                            <p><small>Autor: %s | Ano: %d</small></p>
                        </div>
                        <div class="leitor-box">
                            <div>
                                <h2>Cap. %d - %s</h2>
                                <div id="conteudo" class="pagina-conteudo"></div>
                            </div>
                            <div class="controles">
                                <button id="btnAnt" onclick="mudarPagina(-1)">Anterior</button>
                                <span id="indicador"></span>
                                <button id="btnProx" onclick="mudarPagina(1)">Próxima</button>
                            </div>
                        </div>
                    </div>
                    <script>
                        const paginas = %s;
                        let atual = 0;
                        function renderizar() {
                            document.getElementById('conteudo').innerText = paginas[atual];
                            document.getElementById('indicador').innerText = `Página ${atual + 1} de ${paginas.length}`;
                            document.getElementById('btnAnt').disabled = (atual === 0);
                            document.getElementById('btnProx').disabled = (atual === paginas.length - 1);
                        }
                        function mudarPagina(delta) {
                            atual += delta;
                            renderizar();
                        }
                        function alternarTema() {
                            document.body.classList.toggle('light');
                        }
                        renderizar();
                    </script>
                </body>
                </html>
                """.formatted(
                    manga.getTitulo(),
                    urlCapa,
                    manga.getTitulo(),
                    manga.getTitulo(),
                    manga.getAutor(),
                    manga.getAnoLancamento(),
                    capitulo.getNumero(),
                    capitulo.getTitulo(),
                    paginasJs.toString()
            );

            Path arquivoTemp = Path.of(System.getProperty("java.io.tmpdir"), "leitor_mangatopia.html");
            Files.writeString(arquivoTemp, html, StandardCharsets.UTF_8);

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(arquivoTemp.toUri());
                System.out.println("[Info] Leitor visual aberto no seu navegador!");
            } else {
                System.out.println("[Info] Abra o arquivo gerado em: " + arquivoTemp.toAbsolutePath());
            }
        } catch (Exception e) {
            System.out.println("[Aviso] Nao foi possivel abrir o leitor visual: " + e.getMessage());
        }
    }
}