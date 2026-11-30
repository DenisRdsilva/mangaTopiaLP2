package repository;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import models.assinatura.Assinatura;
import models.catalogo.ItemCatalogo;
import models.catalogo.Manga;
import models.pedido.Pedido;
import models.promocao.CupomDesconto;
import models.usuario.Usuario;

/**
 * "Caixa" com todas as listas do sistema em memória.
 * É ela que vai inteira para o arquivo (por isso é Serializable).
 *
 * ATENÇÃO: todas as classes guardadas aqui (Usuario, Manga, ItemCatalogo,
 * Assinatura, Pedido...) também precisam de "implements Serializable".
 */
public class BancoDadosMemoria implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Manga> mangas = new ArrayList<>();
    private final List<ItemCatalogo> itens = new ArrayList<>();
    private final List<Assinatura> assinaturas = new ArrayList<>();
    private final List<Pedido> pedidos = new ArrayList<>();
    private final List<CupomDesconto> cupons = new ArrayList<>();

    public List<Usuario> getUsuarios() { return usuarios; }
    public List<Manga> getMangas() { return mangas; }
    public List<ItemCatalogo> getItens() { return itens; }
    public List<Assinatura> getAssinaturas() { return assinaturas; }
    public List<Pedido> getPedidos() { return pedidos; }
    public List<CupomDesconto> getCupons() { return cupons; }
}
