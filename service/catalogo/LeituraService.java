package service.catalogo;

import models.catalogo.CapituloDigital;
import exception.catalogo.ConteudoExclusivoAssinantesException;

import java.util.List;

public class LeituraService {

    public List<String> abrirLeitura(CapituloDigital capitulo,
                                    boolean assinaturaAtiva) {

        if (capitulo == null) {
            throw new IllegalArgumentException("Capítulo inválido.");
        }

        if (!assinaturaAtiva) {
            throw new ConteudoExclusivoAssinantesException(
                    "É necessário possuir uma assinatura ativa para acessar a leitura."
            );
        }

        if (!capitulo.isDisponivel()) {
            throw new IllegalArgumentException(
                    "Este capítulo ainda não está disponível para leitura."
            );
        }

        return capitulo.getPaginas();
    }
}