package models.catalogo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Manga implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String titulo;
    private String autor;
    private String genero;
    private int anoLancamento;
    private int faixaEtaria;
    private String sinopse;
    private boolean emPublicacao;
    private List<Capitulo> capitulos;

    // Construtor usado pelo CatalogoRepository (4 parâmetros)
    public Manga(String id, String titulo, String autor, int faixaEtaria) {
        this(id, titulo, autor, "Geral", 2000, faixaEtaria, "Sinopse não informada.", true);
    }

    // Construtor compatível com a estrutura da Sintia (6 parâmetros)
    public Manga(String id, String titulo, String autor, String genero, int anoLancamento, String sinopse) {
        this(id, titulo, autor, genero, anoLancamento, 0, sinopse, true);
    }

    // Construtor completo
    public Manga(String id, String titulo, String autor, String genero, int anoLancamento,
                 int faixaEtaria, String sinopse, boolean emPublicacao) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("O ID do mangá não pode ser vazio.");
        }
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("O título do mangá não pode ser vazio.");
        }
        if (autor == null || autor.trim().isEmpty()) {
            throw new IllegalArgumentException("O autor do mangá não pode ser vazio.");
        }
        if (faixaEtaria < 0 || faixaEtaria > 18) {
            throw new IllegalArgumentException("A faixa etária deve estar entre 0 (Livre) e 18 anos.");
        }

        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.genero = (genero != null && !genero.trim().isEmpty()) ? genero : "Geral";
        this.anoLancamento = anoLancamento;
        this.faixaEtaria = faixaEtaria;
        this.sinopse = (sinopse != null) ? sinopse : "Sinopse não informada.";
        this.emPublicacao = emPublicacao;
        this.capitulos = new ArrayList<>();
    }

    public boolean isPermitidoParaIdade(int idadeLeitor) {
        return idadeLeitor >= this.faixaEtaria;
    }

    public void adicionarCapitulo(Capitulo capitulo) {
        if (capitulo != null) {
            this.capitulos.add(capitulo);
        }
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getAutor() {
        return autor;
    }

    public String getGenero() {
        return genero;
    }

    public int getAnoLancamento() {
        return anoLancamento;
    }

    public int getFaixaEtaria() {
        return faixaEtaria;
    }

    public String getSinopse() {
        return sinopse;
    }

    public boolean isEmPublicacao() {
        return emPublicacao;
    }

    public List<Capitulo> getCapitulos() {
        return new ArrayList<>(capitulos);
    }

    // Setters
    public void setTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new IllegalArgumentException("O título não pode ser vazio.");
        }
        this.titulo = titulo;
    }

    public void setAutor(String autor) {
        if (autor == null || autor.trim().isEmpty()) {
            throw new IllegalArgumentException("O autor não pode ser vazio.");
        }
        this.autor = autor;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public void setAnoLancamento(int anoLancamento) {
        this.anoLancamento = anoLancamento;
    }

    public void setFaixaEtaria(int faixaEtaria) {
        if (faixaEtaria < 0 || faixaEtaria > 18) {
            throw new IllegalArgumentException("A faixa etária deve estar entre 0 e 18 anos.");
        }
        this.faixaEtaria = faixaEtaria;
    }

    public void setSinopse(String sinopse) {
        this.sinopse = sinopse;
    }

    public void setEmPublicacao(boolean emPublicacao) {
        this.emPublicacao = emPublicacao;
    }

    public void setCapitulos(List<Capitulo> capitulos) {
        this.capitulos = (capitulos != null) ? new ArrayList<>(capitulos) : new ArrayList<>();
    }

    @Override
    public String toString() {
        String classificacao = (faixaEtaria == 0) ? "Livre" : "+" + faixaEtaria;
        String status = emPublicacao ? "Em lançamento" : "Concluído";
        return String.format("[%s] %s - Autor: %s | Gênero: %s | Classificação: %s (%s)",
                id, titulo, autor, genero, classificacao, status);
    }
}