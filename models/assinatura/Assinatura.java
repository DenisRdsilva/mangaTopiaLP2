package models.assinatura;

import models.enums.EstadoAssinatura;
import java.io.Serializable;
import java.time.LocalDate;
import exception.assinatura.AssinaturaInativaException;
import exception.assinatura.TransicaoEstadoInvalidaException;

public class Assinatura implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String usuarioID;
    private final PlanoAssinatura plano;
    private EstadoAssinatura estado;
    private LocalDate dataInicio;
    private LocalDate dataFim;

    public Assinatura(String id, String usuarioID, PlanoAssinatura plano) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("O ID da assinatura é obrigatório.");
        }
        if (usuarioID == null || usuarioID.isBlank()) {
            throw new IllegalArgumentException("O ID do usuário é obrigatório.");
        }
        if (plano == null) {
            throw new IllegalArgumentException("Escolher um plano é obrigatório.");
        }

        this.id = id;
        this.usuarioID = usuarioID;
        this.plano = plano;
        this.estado = EstadoAssinatura.PENDENTE;
        this.dataInicio = null;
        this.dataFim = null;
    }

    public void validarAcessoAtivo() throws AssinaturaInativaException {
        if (this.estado != EstadoAssinatura.ATIVA) {
            String motivo = switch (this.estado) {
                case PENDENTE -> "Sua assinatura ainda está aguardando ativação.";
                case SUSPENSA -> "Sua assinatura está temporariamente suspensa.";
                case EXPIRADA -> "Sua assinatura expirou e precisa ser renovada.";
                case CANCELADA -> "Esta assinatura foi cancelada.";
                default -> "Sua assinatura não está ativa no momento.";
            };
            throw new AssinaturaInativaException(motivo);
        }
    }

    public void ativar() throws TransicaoEstadoInvalidaException {
        if (this.estado != EstadoAssinatura.PENDENTE && this.estado != EstadoAssinatura.SUSPENSA) {
            throw new TransicaoEstadoInvalidaException(
                    "Esta assinatura não pode ser ativada porque já está ativa, expirada ou foi cancelada.");
        }

        if (this.dataInicio == null) {
            this.dataInicio = LocalDate.now();
            this.dataFim = this.dataInicio.plusMonths(this.plano.getDuracaoMeses());
        }
        this.estado = EstadoAssinatura.ATIVA;
    }

    public void suspender() throws TransicaoEstadoInvalidaException {
        if (this.estado != EstadoAssinatura.ATIVA) {
            throw new TransicaoEstadoInvalidaException(
                    "Apenas assinaturas ativas podem ser suspensas.");
        }
        this.estado = EstadoAssinatura.SUSPENSA;
    }

    public void cancelar() throws TransicaoEstadoInvalidaException {
        if (this.estado == EstadoAssinatura.CANCELADA || this.estado == EstadoAssinatura.EXPIRADA) {
            throw new TransicaoEstadoInvalidaException(
                    "Esta assinatura já foi encerrada e não pode ser cancelada novamente.");
        }
        this.estado = EstadoAssinatura.CANCELADA;
    }

    public void renovar() throws TransicaoEstadoInvalidaException {
        if (this.estado != EstadoAssinatura.ATIVA && this.estado != EstadoAssinatura.SUSPENSA
                && this.estado != EstadoAssinatura.EXPIRADA) {
            throw new TransicaoEstadoInvalidaException(
                    "Só é possível renovar assinaturas que estejam ativas, suspensas ou expiradas.");
        }
        if (this.estado == EstadoAssinatura.EXPIRADA) {
            this.dataInicio = LocalDate.now();
            this.dataFim = this.dataInicio.plusMonths(this.plano.getDuracaoMeses());
        } else {
            this.dataFim = this.dataFim.plusMonths(this.plano.getDuracaoMeses());
        }
        this.estado = EstadoAssinatura.ATIVA;
    }

    public void verificarExpiracao() {
        if (this.dataFim == null) {
            return;
        }

        LocalDate hoje = LocalDate.now();
        LocalDate limiteCarencia = this.dataFim.plusDays(3);

        if ((this.estado == EstadoAssinatura.ATIVA || this.estado == EstadoAssinatura.SUSPENSA)
                && hoje.isAfter(limiteCarencia)) {
            this.estado = EstadoAssinatura.EXPIRADA;
        } else if (this.estado == EstadoAssinatura.ATIVA && hoje.isAfter(this.dataFim))
            this.estado = EstadoAssinatura.SUSPENSA;
    }

    public String getId() {
        return this.id;
    }

    public String getUsuarioID() {
        return this.usuarioID;
    }

    public PlanoAssinatura getPlano() {
        return this.plano;
    }

    public EstadoAssinatura getEstado() {
        return this.estado;
    }

    public LocalDate getDataInicio() {
        return this.dataInicio;
    }

    public LocalDate getDataFim() {
        return this.dataFim;
    }

}
