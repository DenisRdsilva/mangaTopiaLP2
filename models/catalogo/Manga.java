package models.catalogo;

import java.util.ArrayList;
import java.util.List;

public class Manga {

    private int id;
    private String titulo;
    private String autor;
    private String genero;
    private int anoLancamento;
    private String sinopse;
    private List<Capitulo> capitulos;

    public Manga(int id, String titulo, String autor,
                 String genero, int anoLancamento,
                 String sinopse) {

        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.genero = genero;
        this.anoLancamento = anoLancamento;
        this.sinopse = sinopse;
        this.capitulos = new ArrayList<>();
    }

    // Getters

    public int getId() {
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

    public String getSinopse() {
        return sinopse;
    }

    public List<Capitulo> getCapitulos() {
        return new ArrayList<>(capitulos);
    }

    // Setters

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public void setAnoLancamento(int anoLancamento) {
        this.anoLancamento = anoLancamento;
    }

    public void setSinopse(String sinopse) {
        this.sinopse = sinopse;
    }

    public void setCapitulos(List<Capitulo> capitulos) {
        this.capitulos = new ArrayList<>(capitulos);
    }
}