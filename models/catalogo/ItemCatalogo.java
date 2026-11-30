package models.catalogo;

import java.io.Serializable;
import java.math.BigDecimal;

public abstract class ItemCatalogo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private Manga manga;
    private String titulo;
    private double precoBase;

    // 1. Construtor usado pelo seu VolumeFisico / CatalogoRepository
    public ItemCatalogo(String id, Manga manga, double precoBase) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("O ID do item não pode ser vazio.");
        }
        if (manga == null) {
            throw new IllegalArgumentException("O mangá associado não pode ser nulo.");
        }
        if (precoBase < 0) {
            throw new IllegalArgumentException("O preço base não pode ser negativo.");
        }
        this.id = id;
        this.manga = manga;
        this.titulo = manga.getTitulo();
        this.precoBase = precoBase;
    }

    // 2. Construtor de compatibilidade com a parte digital (int id + BigDecimal)
    public ItemCatalogo(int id, String titulo, BigDecimal preco) {
        this.id = String.valueOf(id);
        this.titulo = (titulo != null) ? titulo : "Sem título";
        this.precoBase = (preco != null) ? preco.doubleValue() : 0.0;
    }

    // Método polimórfico obrigatório (implementado por VolumeFisico e CapituloDigital)
    public abstract double calcularPrecoFinal();

    // Getters
    public String getId() {
        return id;
    }

    public Manga getManga() {
        return manga;
    }

    public String getTitulo() {
        return (titulo != null) ? titulo : (manga != null ? manga.getTitulo() : "");
    }

    public double getPrecoBase() {
        return precoBase;
    }

    public BigDecimal getPreco() {
        return BigDecimal.valueOf(precoBase);
    }

    // Setters
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setPrecoBase(double precoBase) {
        if (precoBase < 0) {
            throw new IllegalArgumentException("O preço base não pode ser negativo.");
        }
        this.precoBase = precoBase;
    }

    public void setPreco(BigDecimal preco) {
        this.precoBase = (preco != null) ? preco.doubleValue() : 0.0;
    }
}