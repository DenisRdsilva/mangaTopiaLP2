package service;

import java.util.List;
import java.util.UUID;

import exception.MangaTopiaException;
import exception.pedido.EstoqueInsuficienteException;
import exception.pedido.PedidoNaoEncontradoException;
import models.catalogo.ItemCatalogo;
import models.catalogo.Manga;
import models.catalogo.VolumeFisico;
import models.enums.EstadoPedido;
import models.pedido.ItemPedido;
import models.pedido.Pedido;
import models.promocao.CupomDesconto;
import repository.dados.PedidoRepository;
import repository.dados.catalogo.CatalogoRepository;

public class LojaVirtualService {
    private PedidoRepository pedidoRepo;
    private CatalogoRepository catalogoRepo;

    public LojaVirtualService(PedidoRepository pedidoRepo, CatalogoRepository catalogoRepo) {
        this.pedidoRepo = pedidoRepo;
        this.catalogoRepo = catalogoRepo;
    }

    // =========================================================
    // 1. CONSULTA E CRUD DE VOLUMES FÍSICOS (ESTOQUE)
    // =========================================================

    public List<ItemCatalogo> listarCatalogoDisponivel() {
        return catalogoRepo.listarTodos();
    }

    public VolumeFisico cadastrarVolumeFisico(String idVolume, String idManga, double precoBase,
            int numeroVolume, double pesoGramas, String dimensoes,
            int estoqueInicial)
            throws MangaTopiaException {
        if (catalogoRepo.buscarPorId(idVolume) != null) {
            throw new MangaTopiaException("Já existe um item cadastrado com o ID '" + idVolume + "'.");
        }
        Manga manga = catalogoRepo.buscarMangaPorId(idManga);
        if (manga == null) {
            throw new MangaTopiaException("Mangá base com ID '" + idManga + "' não encontrado.");
        }

        VolumeFisico novoVolume = new VolumeFisico(
                idVolume.trim().toUpperCase(),
                manga,
                precoBase,
                numeroVolume,
                pesoGramas,
                dimensoes,
                estoqueInicial);
        catalogoRepo.adicionar(novoVolume);
        return novoVolume;
    }

    public void atualizarEstoqueVolume(String idVolume, int quantidadeAdicionar) throws MangaTopiaException {
        ItemCatalogo item = catalogoRepo.buscarPorId(idVolume);
        if (!(item instanceof VolumeFisico vf)) {
            throw new MangaTopiaException("Volume físico com ID '" + idVolume + "' não encontrado.");
        }
        vf.incrementarEstoque(quantidadeAdicionar);
        catalogoRepo.atualizar();
    }

    public void removerVolumeFisico(String idVolume) throws MangaTopiaException {
        ItemCatalogo item = catalogoRepo.buscarPorId(idVolume);
        if (!(item instanceof VolumeFisico)) {
            throw new MangaTopiaException("Volume físico com ID '" + idVolume + "' não encontrado.");
        }
        catalogoRepo.remover(idVolume);
    }

    // =========================================================
    // 2. CARRINHO, CHECKOUT E CANCELAMENTO (LEITOR)
    // =========================================================

    public Pedido criarNovoPedido(String leitorId) {
        String idCurto = "PED-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        return new Pedido(idCurto, leitorId);
    }

    public void adicionarProdutoAoPedido(Pedido pedido, String idItemCatalogo, int quantidade)
            throws MangaTopiaException {
        ItemCatalogo item = catalogoRepo.buscarPorId(idItemCatalogo);
        if (item == null) {
            throw new MangaTopiaException("Produto com ID '" + idItemCatalogo + "' não encontrado no catálogo.");
        }

        if (item instanceof VolumeFisico vf) {
            int jaNoCarrinho = pedido.getItens().stream()
                    .filter(i -> i.getItem().getId().equalsIgnoreCase(idItemCatalogo))
                    .mapToInt(ItemPedido::getQuantidade)
                    .sum();

            if ((jaNoCarrinho + quantidade) > vf.getQuantidadeEstoque()) {
                throw new EstoqueInsuficienteException(
                        String.format("Estoque insuficiente para '%s'. Disponível: %d unidade(s).",
                                vf.getManga().getTitulo(), vf.getQuantidadeEstoque()));
            }
        }

        ItemPedido itemPedido = new ItemPedido(item, quantidade);
        pedido.adicionarItem(itemPedido);
    }

    public void aplicarCupomNoPedido(Pedido pedido, CupomDesconto cupom) throws MangaTopiaException {
        try {
            pedido.aplicarCupom(cupom);
        } catch (IllegalStateException e) {
            throw new MangaTopiaException(e.getMessage());
        }
    }

    public void finalizarEPagarPedido(Pedido pedido) throws MangaTopiaException {
        if (pedido.getItens().isEmpty()) {
            throw new MangaTopiaException("Adicione ao menos um produto antes de finalizar o pedido.");
        }

        for (ItemPedido itemPedido : pedido.getItens()) {
            if (itemPedido.getItem() instanceof VolumeFisico vf) {
                if (vf.getQuantidadeEstoque() < itemPedido.getQuantidade()) {
                    throw new EstoqueInsuficienteException(
                            "O item " + vf.getManga().getTitulo() + " esgotou durante a compra.");
                }
                vf.decrementarEstoque(itemPedido.getQuantidade());
            }
        }

        try {
            pedido.confirmarPagamento();
        } catch (IllegalStateException e) {
            throw new MangaTopiaException(e.getMessage());
        }

        catalogoRepo.atualizar();
        pedidoRepo.salvar(pedido);
    }

    public void cancelarPedido(String pedidoId, String leitorId) throws MangaTopiaException {
        Pedido pedido = pedidoRepo.buscarPorId(pedidoId);
        if (pedido == null || !pedido.getLeitorId().equalsIgnoreCase(leitorId)) {
            throw new PedidoNaoEncontradoException(
                    "Pedido '" + pedidoId + "' não encontrado para o seu usuário.");
        }

        boolean estavaPago = (pedido.getEstado() == EstadoPedido.PAGO);
        pedido.cancelar();

        if (estavaPago) {
            for (ItemPedido itemPedido : pedido.getItens()) {
                if (itemPedido.getItem() instanceof VolumeFisico vf) {
                    vf.incrementarEstoque(itemPedido.getQuantidade());
                }
            }
            catalogoRepo.atualizar();
        }
    }

    // =========================================================
    // 3. RASTREAMENTO E LOGÍSTICA DE ENTREGAS
    // =========================================================

    public List<Pedido> listarPedidosDoLeitor(String leitorId) {
        return pedidoRepo.listarPorLeitor(leitorId);
    }

    public List<Pedido> listarTodosPedidos() {
        return pedidoRepo.listarTodos();
    }

    public Pedido rastrearPedido(String pedidoId) throws PedidoNaoEncontradoException {
        Pedido pedido = pedidoRepo.buscarPorId(pedidoId);
        if (pedido == null) {
            throw new PedidoNaoEncontradoException("Pedido '" + pedidoId + "' não encontrado no sistema.");
        }
        return pedido;
    }

    public void despacharPedido(String pedidoId, String codigoRastreio) throws MangaTopiaException {
        Pedido pedido = rastrearPedido(pedidoId);
        try {
            pedido.despacharEntrega(codigoRastreio);
        } catch (IllegalStateException | IllegalArgumentException e) {
            throw new MangaTopiaException(e.getMessage());
        }
    }

    public void confirmarEntregaPedido(String pedidoId) throws MangaTopiaException {
        Pedido pedido = rastrearPedido(pedidoId);
        try {
            pedido.confirmarEntrega();
        } catch (IllegalStateException e) {
            throw new MangaTopiaException(e.getMessage());
        }
    }

    public VolumeFisico cadastrarVolumeComNovoManga(String idVolume, String idManga, String tituloManga,
            String autorManga, int faixaEtaria, double precoBase,
            int numeroVolume, double pesoGramas, String dimensoes,
            int estoqueInicial) throws MangaTopiaException {
        if (catalogoRepo.buscarPorId(idVolume) != null) {
            throw new MangaTopiaException("Já existe um item cadastrado com o ID '" + idVolume + "'.");
        }
        Manga manga = catalogoRepo.buscarMangaPorId(idManga);
        if (manga == null) {
            manga = new Manga(idManga.trim().toUpperCase(), tituloManga, autorManga, faixaEtaria);
        }

        VolumeFisico novoVolume = new VolumeFisico(
                idVolume.trim().toUpperCase(),
                manga,
                precoBase,
                numeroVolume,
                pesoGramas,
                dimensoes,
                estoqueInicial);
        catalogoRepo.adicionar(novoVolume);
        return novoVolume;
    }

    // Retorna true se existir ao menos 1 volume físico desse mangá com estoque > 0
    public boolean isMangaDisponivelFisico(String idManga) {
        if (idManga == null || idManga.isBlank())
            return false;

        return catalogoRepo.listarTodos().stream()
                .filter(item -> item instanceof VolumeFisico)
                .map(item -> (VolumeFisico) item)
                .anyMatch(vf -> vf.getManga() != null
                        && vf.getManga().getId().equalsIgnoreCase(idManga.trim())
                        && vf.getQuantidadeEstoque() > 0);
    }

    // Lista todos os volumes físicos de um mangá específico (opcional: apenas com
    // estoque > 0)
    public List<VolumeFisico> listarVolumesFisicosPorManga(String idManga, boolean apenasComEstoque) {
        if (idManga == null || idManga.isBlank())
            return List.of();

        return catalogoRepo.listarTodos().stream()
                .filter(item -> item instanceof VolumeFisico)
                .map(item -> (VolumeFisico) item)
                .filter(vf -> vf.getManga() != null
                        && vf.getManga().getId().equalsIgnoreCase(idManga.trim()))
                .filter(vf -> !apenasComEstoque || vf.getQuantidadeEstoque() > 0)
                .toList();
    }

    // Lista apenas os volumes físicos que realmente possuem estoque disponível para
    // compra
    public List<VolumeFisico> listarVolumesFisicosEmEstoque() {
        return catalogoRepo.listarTodos().stream()
                .filter(item -> item instanceof VolumeFisico)
                .map(item -> (VolumeFisico) item)
                .filter(vf -> vf.getQuantidadeEstoque() > 0)
                .toList();
    }
}