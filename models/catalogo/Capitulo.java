package models.catalogo;

public class Capitulo {

    private String id;
    private String titulo;
    private int numero;
    private String descricao;
    private Manga manga;

    public Capitulo(String id, String titulo, int numero,
                   String descricao, Manga manga) {

        this.id = id;
        this.titulo = titulo;
        this.numero = numero;
        this.descricao = descricao;
        this.manga = manga;
    }

    // Getters

    public String getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public int getNumero() {
        return numero;
    }

    public String getDescricao() {
        return descricao;
    }

    public Manga getManga() {
        return manga;
    }

    // Setters

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void setManga(Manga manga) {
        this.manga = manga;
    }
}