package models.catalogo;

import java.util.ArrayList;
import java.util.List;

public class CapituloDigital extends Capitulo {

    private List<String> paginas;
    private boolean disponivel;

    public CapituloDigital(String id, String titulo,
                          int numero, String descricao,
                          Manga manga, List<String> paginas,
                          boolean disponivel) {

        super(id, titulo, numero, descricao, manga);
        this.paginas = new ArrayList<>(paginas);
        this.disponivel = disponivel;
    }

    // Getters

    public List<String> getPaginas() {
        return new ArrayList<>(paginas);
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    // Setters

    public void setPaginas(List<String> paginas) {
        this.paginas = new ArrayList<>(paginas);
    }

    public void setDisponivel(boolean disponivel) {
        this.disponivel = disponivel;
    }
}