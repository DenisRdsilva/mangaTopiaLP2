package service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import exception.MangaTopiaException;
import models.promocao.CupomAssinante;
import models.promocao.CupomDesconto;
import models.promocao.CupomFreteGratis;
import repository.BancoDadosMemoria;

public class PromocaoCupomService {
    private final List<CupomDesconto> cupons;

    public PromocaoCupomService(BancoDadosMemoria banco) {
        this.cupons = banco.getCupons();
    }

    public List<CupomDesconto> listarTodos() {
        return new ArrayList<>(cupons);
    }

    public CupomDesconto buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) return null;
        String buscado = codigo.trim().toUpperCase();
        for (CupomDesconto c : cupons) {
            if (c.getCodigo().equalsIgnoreCase(buscado)) {
                return c;
            }
        }
        return null;
    }

    public CupomAssinante cadastrarCupomAssinante(String codigo, String descricao, LocalDate validade)
            throws MangaTopiaException {
        validarCodigoUnico(codigo);
        try {
            CupomAssinante cupom = new CupomAssinante(codigo, descricao, validade);
            cupons.add(cupom);
            return cupom;
        } catch (RuntimeException e) {
            throw new MangaTopiaException(e.getMessage());
        }
    }

    public CupomFreteGratis cadastrarCupomFreteGratis(String codigo, String descricao,
                                                      LocalDate validade, double valorMinimo)
            throws MangaTopiaException {
        validarCodigoUnico(codigo);
        try {
            CupomFreteGratis cupom = new CupomFreteGratis(codigo, descricao, validade, valorMinimo);
            cupons.add(cupom);
            return cupom;
        } catch (RuntimeException e) {
            throw new MangaTopiaException(e.getMessage());
        }
    }

    public void removerCupom(String codigo) throws MangaTopiaException {
        CupomDesconto existente = buscarPorCodigo(codigo);
        if (existente == null) {
            throw new MangaTopiaException("Cupom '" + codigo + "' nao encontrado.");
        }
        cupons.remove(existente);
    }

    private void validarCodigoUnico(String codigo) throws MangaTopiaException {
        if (buscarPorCodigo(codigo) != null) {
            throw new MangaTopiaException("Ja existe um cupom cadastrado com o codigo '" + codigo.trim().toUpperCase() + "'.");
        }
    }
}