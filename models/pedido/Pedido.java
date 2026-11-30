package models.pedido;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import exception.pedido.CancelamentoPedidoInvalidoException;
import models.enums.EstadoPedido;
import models.promocao.CupomDesconto;

public class Pedido implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String leitorId;
    private List<ItemPedido> itens;
    private LocalDateTime dataCriacao;
    private EstadoPedido estado;
    private CupomDesconto cupomAplicado;
    private String codigoRastreio;

    public Pedido(String id, String leitorId) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("O ID do pedido não pode ser vazio.");
        }
        this.id = id;
        this.leitorId = (leitorId != null && !leitorId.trim().isEmpty()) ? leitorId : "USR-TESTE";
        this.itens = new ArrayList<>();
        this.dataCriacao = LocalDateTime.now();
        this.estado = EstadoPedido.AGUARDANDO_PAGAMENTO;
        this.codigoRastreio = "Aguardando postagem";
    }

    public void adicionarItem(ItemPedido novoItem) {
        if (this.estado != EstadoPedido.AGUARDANDO_PAGAMENTO) {
            throw new IllegalStateException("Não é possível alterar itens de um pedido que não está aguardando pagamento.");
        }
        if (novoItem == null) {
            throw new IllegalArgumentException("O item do pedido não pode ser nulo.");
        }

        for (ItemPedido itemExistente : itens) {
            if (itemExistente.getItem().getId().equals(novoItem.getItem().getId())) {
                itemExistente.setQuantidade(novoItem.getQuantidade());
                return;
            }
        }
        this.itens.add(novoItem);
    }

    public void aplicarCupom(CupomDesconto cupom) {
        if (this.estado != EstadoPedido.AGUARDANDO_PAGAMENTO) {
            throw new IllegalStateException("Cupons só podem ser aplicados antes do pagamento.");
        }
        this.cupomAplicado = cupom;
    }

    // --- Máquina de Estados Dinâmica ---

    public void confirmarPagamento() {
        if (this.estado != EstadoPedido.AGUARDANDO_PAGAMENTO) {
            throw new IllegalStateException(
                "Transição inválida: não é possível pagar um pedido no estado '" + this.estado + "'."
            );
        }
        if (this.itens.isEmpty()) {
            throw new IllegalStateException("Não é possível confirmar pagamento de um pedido vazio.");
        }
        this.estado = EstadoPedido.PAGO;
    }

    public void despacharEntrega(String codigoRastreio) {
        if (this.estado != EstadoPedido.PAGO) {
            throw new IllegalStateException(
                "Transição inválida: o pedido precisa estar PAGO antes de ser enviado (Estado atual: " + this.estado + ")."
            );
        }
        if (codigoRastreio == null || codigoRastreio.trim().isEmpty()) {
            throw new IllegalArgumentException("O código de rastreio não pode ser vazio.");
        }
        this.codigoRastreio = codigoRastreio.trim().toUpperCase();
        this.estado = EstadoPedido.ENVIADO;
    }

    public void confirmarEntrega() {
        if (this.estado != EstadoPedido.ENVIADO) {
            throw new IllegalStateException(
                "Transição inválida: o pedido só pode ser marcado como ENTREGUE após ser ENVIADO (Estado atual: " + this.estado + ")."
            );
        }
        this.estado = EstadoPedido.ENTREGUE;
    }

    public void cancelar() throws CancelamentoPedidoInvalidoException {
        if (this.estado == EstadoPedido.ENVIADO || this.estado == EstadoPedido.ENTREGUE) {
            throw new CancelamentoPedidoInvalidoException(
                "Não é possível cancelar o pedido " + this.id + " pois ele já se encontra no estado: " + this.estado
            );
        }
        if (this.estado == EstadoPedido.CANCELADO) {
            throw new CancelamentoPedidoInvalidoException("Este pedido já está cancelado.");
        }
        this.estado = EstadoPedido.CANCELADO;
    }

    // --- Cálculos ---

    public double calcularValorBruto() {
        double total = 0.0;
        for (ItemPedido item : itens) {
            total += item.calcularSubtotal();
        }
        return total;
    }

    public double calcularValorFinal() {
        double bruto = calcularValorBruto();
        if (cupomAplicado != null) {
            return cupomAplicado.aplicarDesconto(bruto);
        }
        return bruto;
    }

    // --- Getters ---

    public String getId() {
        return id;
    }

    public String getLeitorId() {
        return leitorId;
    }

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public String getCodigoRastreio() {
        return codigoRastreio;
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Pedido [%s] | Data: %s | Status: %s\n", id, dataCriacao.format(fmt), estado));
        sb.append(String.format("Rastreio: %s\n", codigoRastreio));

        if (itens.isEmpty()) {
            sb.append("  (Carrinho vazio)\n");
        } else {
            for (ItemPedido item : itens) {
                sb.append("  - ").append(item.toString()).append("\n");
            }
        }
        sb.append(String.format("Total: R$ %.2f", calcularValorFinal()));
        return sb.toString();
    }
}