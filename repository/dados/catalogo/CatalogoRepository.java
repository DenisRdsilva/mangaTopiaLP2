package repository.dados.catalogo;

import java.util.ArrayList;
import java.util.List;

import models.catalogo.ItemCatalogo;
import models.catalogo.Manga;
import repository.BancoDadosMemoria;

public class CatalogoRepository {

    private final List<Manga> mangas;
    private final List<ItemCatalogo> itens;

    public CatalogoRepository(BancoDadosMemoria banco) {
        this.mangas = banco.getMangas();
        this.itens = banco.getItens();
    }

    // =========================================================
    // 1. MÉTODOS DE MANGÁS (Usados pelo CatalogoService)
    // =========================================================

    public void salvarManga(Manga manga) {
        if (manga == null) {
            throw new IllegalArgumentException("O mangá não pode ser nulo.");
        }
        mangas.removeIf(m -> m.getId() != null && m.getId().trim().equalsIgnoreCase(manga.getId().trim()));
        mangas.add(manga);
    }

    public Manga buscarManga(String id) {
        if (id == null || id.isBlank()) return null;
        String buscado = id.trim();
        for (Manga m : mangas) {
            if (m.getId() != null && m.getId().trim().equalsIgnoreCase(buscado)) {
                return m;
            }
        }
        return null;
    }

    public List<Manga> listarMangas() {
        return new ArrayList<>(mangas);
    }

    public boolean removerManga(String id) {
        if (id == null || id.isBlank()) return false;
        String buscado = id.trim();
        return mangas.removeIf(m -> m.getId() != null && m.getId().trim().equalsIgnoreCase(buscado));
    }

    public boolean existeManga(String id) {
        return buscarManga(id) != null;
    }

    // =========================================================
    // 2. MÉTODOS DE ITENS / VOLUMES FÍSICOS (Usados pelo LojaVirtualService)
    // =========================================================

    public List<ItemCatalogo> listarTodos() {
        return new ArrayList<>(itens);
    }

    public ItemCatalogo buscarPorId(String id) {
        if (id == null || id.isBlank()) return null;
        String buscado = id.trim();
        for (ItemCatalogo item : itens) {
            if (item.getId() != null && item.getId().trim().equalsIgnoreCase(buscado)) {
                return item;
            }
        }
        return null;
    }

    public Manga buscarMangaPorId(String idManga) {
        // Procura primeiro na lista principal de mangás; se não achar, procura nos itens
        Manga m = buscarManga(idManga);
        if (m != null) return m;

        if (idManga == null || idManga.isBlank()) return null;
        String buscado = idManga.trim();
        for (ItemCatalogo item : itens) {
            if (item.getManga() != null
                    && item.getManga().getId() != null
                    && item.getManga().getId().trim().equalsIgnoreCase(buscado)) {
                return item.getManga();
            }
        }
        return null;
    }

    public void adicionar(ItemCatalogo item) {
        if (item == null) {
            throw new IllegalArgumentException("O item do catálogo não pode ser nulo.");
        }
        itens.add(item);
    }

    public void salvar(ItemCatalogo item) {
        adicionar(item);
    }

    public void atualizar() {
        // Em memória os objetos já são atualizados por referência
    }

    public boolean remover(String id) {
        if (id == null || id.isBlank()) return false;
        String buscado = id.trim();
        return itens.removeIf(i -> i.getId() != null && i.getId().trim().equalsIgnoreCase(buscado));
    }
}