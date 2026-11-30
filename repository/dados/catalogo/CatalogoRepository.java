package repository.dados.catalogo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import models.catalogo.Manga;

public class CatalogoRepository {

    private Map<String, Manga> mangas = new HashMap<>();

    // Armazenar mangá
    public void salvarManga(Manga manga) {
        if (manga == null) {
            throw new IllegalArgumentException("O mangá não pode ser nulo.");
        }
        mangas.put(manga.getId(), manga);
    }

    // Recuperar mangá por ID (String)
    public Manga buscarManga(String id) {
        return mangas.get(id);
    }

    // Sobrecarga para compatibilidade com chamadas que passam int
    public Manga buscarManga(int id) {
        return mangas.get(String.valueOf(id));
    }

    // Recuperar todos os mangás
    public List<Manga> listarMangas() {
        return new ArrayList<>(mangas.values());
    }

    // Remover mangá (String)
    public Manga removerManga(String id) {
        return mangas.remove(id);
    }

    // Sobrecarga para compatibilidade com int
    public Manga removerManga(int id) {
        return mangas.remove(String.valueOf(id));
    }

    // Verificar se ID existe (String)
    public boolean existeManga(String id) {
        return mangas.containsKey(id);
    }

    // Sobrecarga para compatibilidade com int
    public boolean existeManga(int id) {
        return mangas.containsKey(String.valueOf(id));
    }
}