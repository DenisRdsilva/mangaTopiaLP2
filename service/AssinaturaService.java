package service;

import exception.assinatura.AssinaturaInativaException;
import exception.assinatura.TransicaoEstadoInvalidaException;
import models.assinatura.Assinatura;
import models.assinatura.PlanoAssinatura;
import models.enums.EstadoAssinatura;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AssinaturaService {
    private final Map<String, Assinatura> assinaturas = new HashMap<>();

    private Assinatura buscarOuFalhar(String assinaturaId) {
        Assinatura assinatura = assinaturas.get(assinaturaId);
        if (assinatura == null) {
            throw new IllegalArgumentException("Assinatura não encontrada.");
        }
        assinatura.verificarExpiracao();
        return assinatura;
    }

    public Assinatura criarAssinatura(String usuarioID, PlanoAssinatura plano) {

        if (usuarioID == null || usuarioID.isBlank()) {
            throw new IllegalArgumentException("O identificador do usuário é obrigatório.");
        }
        if (plano == null) {
            throw new IllegalArgumentException("O plano da assinatura é obrigatório.");
        }

        for (Assinatura a : assinaturas.values()) {
            a.verificarExpiracao();
            if (a.getUsuarioID().equals(usuarioID)
                    && (a.getEstado() == EstadoAssinatura.ATIVA || a.getEstado() == EstadoAssinatura.PENDENTE || a.getEstado() == EstadoAssinatura.SUSPENSA)) {
                throw new IllegalArgumentException("O usuário já possui uma assinatura ativa, suspensa ou pendente.");
            }
        }

        String id = UUID.randomUUID().toString();
        Assinatura novAssinatura = new Assinatura(id, usuarioID, plano);
        assinaturas.put(id, novAssinatura);
        return novAssinatura;
    }

    public void ativarAssinatura(String assinaturaId) throws TransicaoEstadoInvalidaException {
        Assinatura assinatura = buscarOuFalhar(assinaturaId);
        assinatura.ativar();
    }

    public void suspenderAssinatura(String assinaturaId) throws TransicaoEstadoInvalidaException {
        Assinatura assinatura = buscarOuFalhar(assinaturaId);
        assinatura.suspender();
    }

    public void cancelarAssinatura(String assinaturaId) throws TransicaoEstadoInvalidaException {
        Assinatura assinatura = buscarOuFalhar(assinaturaId);
        assinatura.cancelar();
    }

    public void renovarAssinatura(String assinaturaId) throws TransicaoEstadoInvalidaException {
        Assinatura assinatura = buscarOuFalhar(assinaturaId);
        assinatura.renovar();
    }

    public void validarAcessoAssinatura(String assinaturaId) throws AssinaturaInativaException {
        Assinatura assinatura = buscarOuFalhar(assinaturaId);
        assinatura.validarAcessoAtivo();
    }

    public Assinatura buscarPorId(String assinaturaId) {
        return buscarOuFalhar(assinaturaId);
    }

    public Assinatura buscarAtivaPorUsuario(String usuarioID) {
        for (Assinatura a : assinaturas.values()) {
            a.verificarExpiracao();
            if (a.getUsuarioID().equals(usuarioID) && a.getEstado() == EstadoAssinatura.ATIVA) {
                return a;
            }
        }
        return null;
    }

    public boolean usuarioPossuiAssinaturaAtiva(String usuarioID){
        return buscarAtivaPorUsuario(usuarioID) != null;
    }
}
