package service.catalogo;

import java.util.ArrayList;
import java.util.List;

import exception.catalogo.CapituloNaoEncontradoException;
import exception.catalogo.MangaNaoEncontradoException;
import models.catalogo.Capitulo;
import models.catalogo.CapituloDigital;
import models.catalogo.Manga;
import repository.dados.catalogo.CatalogoRepository;

public class CatalogoService {

    private CatalogoRepository repository;

    // Construtor
    public CatalogoService(CatalogoRepository repository) {
        this.repository = repository;
    }

    // ======== GERENCIAMENTO DE MANGÁS =========

    // Cadastrar mangá
    public void cadastrarManga(Manga manga) {

        if (manga == null) {
            throw new IllegalArgumentException(
                "Mangá não informado."
            );
        }

        if (repository.existeManga(manga.getId())) {
            throw new IllegalArgumentException(
                "Já existe um mangá com esse ID."
            );
        }

        validarDadosManga(manga);

        repository.salvarManga(manga);
    }

    // Consultar por ID
    public Manga consultarManga(String id) {

        Manga manga = repository.buscarManga(id);

        if (manga == null) {
            throw new MangaNaoEncontradoException(
                "Mangá não encontrado."
            );
        }

        return manga;
    }

    // Listar todos os mangás
    public List<Manga> listarMangas() {
        return repository.listarMangas();
    }

    // Consultar por título
    public List<Manga> consultarPorTitulo(String titulo) {

        validarTextoBusca(titulo);

        List<Manga> resultado = new ArrayList<>();

        for (Manga manga : repository.listarMangas()) {

            if (manga.getTitulo().toLowerCase()
                    .contains(titulo.trim().toLowerCase())) {

                resultado.add(manga);
            }
        }

        return resultado;
    }

    // Consultar por gênero
    public List<Manga> consultarPorGenero(String genero) {

        validarTextoBusca(genero);

        List<Manga> resultado = new ArrayList<>();

        for (Manga manga : repository.listarMangas()) {

            if (manga.getGenero().equalsIgnoreCase(
                    genero.trim())) {

                resultado.add(manga);
            }
        }

        return resultado;
    }

    // Consultar por sinopse
    public List<Manga> consultarPorSinopse(String palavra) {

        validarTextoBusca(palavra);

        List<Manga> resultado = new ArrayList<>();

        for (Manga manga : repository.listarMangas()) {

            if (manga.getSinopse().toLowerCase()
                    .contains(palavra.trim().toLowerCase())) {

                resultado.add(manga);
            }
        }

        return resultado;
    }

    // Consultar por ano de lançamento
    public List<Manga> consultarPorAno(int ano) {

        List<Manga> resultado = new ArrayList<>();

        for (Manga manga : repository.listarMangas()) {

            if (manga.getAnoLancamento() == ano) {
                resultado.add(manga);
            }
        }

        return resultado;
    }

    // Editar mangá
    public void editarManga(String id, String titulo,
                            String autor, String genero,
                            int anoLancamento, String sinopse) {

        Manga manga = consultarManga(id);

        validarDados(titulo, autor, genero,
                     anoLancamento, sinopse);

        manga.setTitulo(titulo.trim());
        manga.setAutor(autor.trim());
        manga.setGenero(genero.trim());
        manga.setAnoLancamento(anoLancamento);
        manga.setSinopse(sinopse.trim());

        repository.salvarManga(manga);
    }

    // Remover mangá
    public void removerManga(String id) {

        consultarManga(id);

        repository.removerManga(id);
    }

    // ======== GERENCIAMENTO DE CAPÍTULOS ==========
   
    // Cadastrar capítulo
    public void cadastrarCapitulo(String idManga,
                                 Capitulo capitulo) {

        Manga manga = consultarManga(idManga);

        if (capitulo == null) {
            throw new IllegalArgumentException(
                "Capítulo não informado."
            );
        }

        validarDadosCapitulo(capitulo);

        if (capitulo.getManga() != manga) {
            throw new IllegalArgumentException(
                "O capítulo não pertence ao mangá informado."
            );
        }

        List<Capitulo> capitulos = manga.getCapitulos();

        // Verificar ID duplicado
        for (Capitulo existente : capitulos) {

            if (existente.getId() == capitulo.getId()) {
                throw new IllegalArgumentException(
                    "Já existe um capítulo com esse ID."
                );
            }

            if (existente.getNumero() == capitulo.getNumero()) {
                throw new IllegalArgumentException(
                    "Esse número de capítulo já existe no mangá."
                );
            }
        }

        capitulos.add(capitulo);

        manga.setCapitulos(capitulos);

        repository.salvarManga(manga);
    }

    // Consultar capítulo por ID
    public Capitulo consultarCapitulo(String idManga,
                                     String idCapitulo) {

        Manga manga = consultarManga(idManga);

        for (Capitulo capitulo : manga.getCapitulos()) {

            if (capitulo.getId() == idCapitulo) {
                return capitulo;
            }
        }

        throw new CapituloNaoEncontradoException(
            "Capítulo não encontrado."
        );
    }

    // Listar capítulos de um mangá
    public List<Capitulo> listarCapitulos(String idManga) {

        Manga manga = consultarManga(idManga);

        return manga.getCapitulos();
    }

    // Editar capítulo
    public void editarCapitulo(String idManga,
                              String idCapitulo,
                              String titulo,
                              int numero,
                              String descricao) {

        Manga manga = consultarManga(idManga);

        Capitulo capitulo = consultarCapitulo(
            idManga, idCapitulo
        );

        validarDados(titulo, descricao);

        if (numero <= 0) {
            throw new IllegalArgumentException(
                "Número do capítulo inválido."
            );
        }

        for (Capitulo outro : manga.getCapitulos()) {

            if (outro.getId() != idCapitulo
                    && outro.getNumero() == numero) {

                throw new IllegalArgumentException(
                    "Esse número já pertence a outro capítulo."
                );
            }
        }

        capitulo.setTitulo(titulo.trim());
        capitulo.setNumero(numero);
        capitulo.setDescricao(descricao.trim());

        repository.salvarManga(manga);
    }

    // Remover capítulo
    public void removerCapitulo(String idManga,
                               String idCapitulo) {

        Manga manga = consultarManga(idManga);

        Capitulo capitulo = consultarCapitulo(
            idManga, idCapitulo
        );

        List<Capitulo> capitulos = manga.getCapitulos();

        capitulos.remove(capitulo);

        manga.setCapitulos(capitulos);

        repository.salvarManga(manga);
    }

    // Atualizar disponibilidade digital
    public void atualizarDisponibilidade(
            String idManga, String idCapitulo,
            boolean disponivel) {

        Capitulo capitulo = consultarCapitulo(
            idManga, idCapitulo
        );

        if (!(capitulo instanceof CapituloDigital)) {
            throw new IllegalArgumentException(
                "O capítulo não é digital."
            );
        }

        CapituloDigital digital =
            (CapituloDigital) capitulo;

        digital.setDisponivel(disponivel);

        repository.salvarManga(
            consultarManga(idManga)
        );
    }

    // ========= VALIDAÇÕES =========

    private void validarDadosManga(Manga manga) {

        validarDados(
            manga.getTitulo(),
            manga.getAutor(),
            manga.getGenero(),
            manga.getAnoLancamento(),
            manga.getSinopse()
        );
    }

    private void validarDados(String titulo,
                              String autor,
                              String genero,
                              int ano,
                              String sinopse) {

        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Título obrigatório."
            );
        }

        if (autor == null || autor.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Autor obrigatório."
            );
        }

        if (genero == null || genero.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Gênero obrigatório."
            );
        }

        if (ano <= 0) {
            throw new IllegalArgumentException(
                "Ano de lançamento inválido."
            );
        }

        if (sinopse == null || sinopse.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Sinopse obrigatória."
            );
        }
    }

    private void validarDados(String titulo,
                              String descricao) {

        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Título obrigatório."
            );
        }

        if (descricao == null || descricao.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Descrição obrigatória."
            );
        }
    }

    private void validarDadosCapitulo(Capitulo capitulo) {

        validarDados(
            capitulo.getTitulo(),
            capitulo.getDescricao()
        );

        if (capitulo.getNumero() <= 0) {
            throw new IllegalArgumentException(
                "Número do capítulo inválido."
            );
        }
    }

    private void validarTextoBusca(String texto) {

        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Informe um critério de pesquisa."
            );
        }
    }
}