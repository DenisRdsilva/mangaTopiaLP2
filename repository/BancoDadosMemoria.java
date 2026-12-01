package repository;

import java.util.ArrayList;
import java.util.List;

import models.assinatura.Assinatura;
import models.catalogo.ItemCatalogo;
import models.catalogo.Manga;
import models.pedido.Pedido;
import models.promocao.CupomDesconto;
import models.usuario.Usuario;

public class BancoDadosMemoria {
    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Assinatura> assinaturas = new ArrayList<>();
    private final List<Manga> mangas = new ArrayList<>();
    private final List<ItemCatalogo> itens = new ArrayList<>();
    private final List<Pedido> pedidos = new ArrayList<>();
    private final List<CupomDesconto> cupons = new ArrayList<>();

    public List<Usuario> getUsuarios() {
        return usuarios;
    }

    public List<Assinatura> getAssinaturas() {
        return assinaturas;
    }

    public List<Manga> getMangas() {
        return mangas;
    }

    public List<ItemCatalogo> getItens() {
        return itens;
    }

    public List<Pedido> getPedidos() {
        return pedidos;
    }

    public List<CupomDesconto> getCupons() {
        return cupons;
    }
}