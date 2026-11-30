package repository.dados.catalogo;

import models.catalogo.Manga;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CatalogoRepository {

    private Map<Integer, Manga> mangas = new HashMap<>();

    // Armazenar mangá
    public void salvarManga(Manga manga) {
        mangas.put(manga.getId(), manga);
    }

    // Recuperar mangá por ID
    public Manga buscarManga(int id) {
        return mangas.get(id);
    }

    // Recuperar todos os mangás
    public List<Manga> listarMangas() {
        return new ArrayList<>(mangas.values());
    }

    // Remover mangá do armazenamento
    public Manga removerManga(int id) {
        return mangas.remove(id);
    }

    // Verificar se ID existe
    public boolean existeManga(int id) {
        return mangas.containsKey(id);
    }
}