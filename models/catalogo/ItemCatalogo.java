package models.catalogo;

import java.math.BigDecimal;

public abstract class ItemCatalogo {

    private int id;
    private String titulo;
    private BigDecimal preco;

    public ItemCatalogo(int id, String titulo,
                       BigDecimal preco) {

        this.id = id;
        this.titulo = titulo;
        this.preco = preco;
    }

    // Getters

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    // Setters

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }
}