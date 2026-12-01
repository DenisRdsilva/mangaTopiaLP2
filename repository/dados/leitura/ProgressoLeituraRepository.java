package repository.dados.leitura;

import java.util.ArrayList;
import java.util.List;

import models.leitura.ProgressoLeitura;

public class ProgressoLeituraRepository {

    private List<ProgressoLeitura> progressos = new ArrayList<>();

    public void salvar(ProgressoLeitura progresso) {
        for (int i = 0; i < progressos.size(); i++) {
            ProgressoLeitura existente = progressos.get(i);
            if (existente.getId() == progresso.getId()) {
                progressos.set(i, progresso);
                return;
            }
        }
        progressos.add(progresso);
    }

    public List<ProgressoLeitura> listarTodos() {
        return new ArrayList<>(progressos);
    }

    public List<ProgressoLeitura> buscarPorUsuario(String idUsuario) {
        List<ProgressoLeitura> resultado = new ArrayList<>();
        if (idUsuario == null) return resultado;

        for (ProgressoLeitura progresso : progressos) {
            if (progresso.getUsuario().getId().equalsIgnoreCase(idUsuario)) {
                resultado.add(progresso);
            }
        }
        return resultado;
    }

    public ProgressoLeitura buscarPorUsuarioEManga(String idUsuario, String idManga) {
        if (idUsuario == null || idManga == null) return null;

        for (ProgressoLeitura progresso : progressos) {
            if (progresso.getUsuario().getId().equalsIgnoreCase(idUsuario)
                    && progresso.getManga().getId().equalsIgnoreCase(idManga)) {
                return progresso;
            }
        }
        return null;
    }

    public void remover(ProgressoLeitura progresso) {
        progressos.remove(progresso);
    }
}