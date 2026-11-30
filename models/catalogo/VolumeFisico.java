package models.catalogo;

import java.math.BigDecimal;

public class VolumeFisico extends ItemCatalogo {

    private Manga manga;
    private int numeroVolume;
    private int estoque;

    public VolumeFisico(int id, String titulo,
                       BigDecimal preco, Manga manga,
                       int numeroVolume, int estoque) {

        super(id, titulo, preco);
        this.manga = manga;
        this.numeroVolume = numeroVolume;
        this.estoque = estoque;
    }

    // Getters

    public Manga getManga() {
        return manga;
    }

    public int getNumeroVolume() {
        return numeroVolume;
    }

    public int getEstoque() {
        return estoque;
    }

    // Setters

    public void setManga(Manga manga) {
        this.manga = manga;
    }

    public void setNumeroVolume(int numeroVolume) {
        this.numeroVolume = numeroVolume;
    }

    public void setEstoque(int estoque) {
        this.estoque = estoque;
    }
}