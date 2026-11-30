package service.leitura;

import java.util.ArrayList;
import java.util.List;

import models.leitura.ProgressoLeitura;
import models.usuario.Usuario;
import models.catalogo.Manga;
import models.catalogo.CapituloDigital;
import repository.dados.leitura.ProgressoLeituraRepository;

public class LeituraService {

    private ProgressoLeituraRepository repository;

    private int proximoId = 1;

    public LeituraService(ProgressoLeituraRepository repository) {
        this.repository = repository;
    }

    // Inicia ou recupera a leitura
    public ProgressoLeitura iniciarLeitura(
            Usuario usuario, Manga manga,
            CapituloDigital capitulo, boolean assinaturaAtiva) {

        if (usuario == null || manga == null || capitulo == null) {
            throw new IllegalArgumentException(
                    "Usuario, manga e capitulo devem ser informados.");
        }

        if (!assinaturaAtiva) {
            throw new IllegalArgumentException(
                    "Uma assinatura ativa e necessaria para ler.");
        }

        if (!capitulo.isDisponivel()) {
            throw new IllegalArgumentException(
                    "Este capitulo ainda nao esta disponivel.");
        }

        ProgressoLeitura progresso =
                repository.buscarPorUsuarioEManga(
                        usuario.getId(), manga.getId());

        if (progresso != null) {

            progresso.setCapitulo(capitulo);

            if (progresso.isConcluido()) {
                progresso.setPaginaAtual(1);
                progresso.setConcluido(false);
            }

            repository.salvar(progresso);

            return progresso;
        }

        ProgressoLeitura novoProgresso =
                new ProgressoLeitura(
                        proximoId++,
                        usuario,
                        manga,
                        capitulo,
                        1,
                        false
                );

        repository.salvar(novoProgresso);

        return novoProgresso;
    }

    // Salva a pagina atual
    public void salvarProgresso(
            ProgressoLeitura progresso, int pagina) {

        if (progresso == null) {
            throw new IllegalArgumentException(
                    "Progresso de leitura nao encontrado.");
        }

        if (pagina < 1) {
            throw new IllegalArgumentException(
                    "A pagina deve ser maior que zero.");
        }

        progresso.setPaginaAtual(pagina);
        progresso.setConcluido(false);

        repository.salvar(progresso);
    }

    // Recupera o progresso de determinado manga
    public ProgressoLeitura continuarLeitura(
            Usuario usuario, Manga manga) {

        if (usuario == null || manga == null) {
            throw new IllegalArgumentException(
                    "Usuario e manga devem ser informados.");
        }

        return repository.buscarPorUsuarioEManga(
                usuario.getId(), manga.getId());
    }

    // Lista os progressos do usuario
    public List<ProgressoLeitura> listarLeiturasEmAndamento(
            Usuario usuario) {

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "Usuario nao informado.");
        }

        List<ProgressoLeitura> todos =
                repository.buscarPorUsuario(usuario.getId());

        List<ProgressoLeitura> emAndamento =
                new ArrayList<>();

        for (ProgressoLeitura progresso : todos) {

            if (!progresso.isConcluido()) {
                emAndamento.add(progresso);
            }
        }

        return emAndamento;
    }

    // Marca o capitulo como concluido
    public void concluirCapitulo(ProgressoLeitura progresso) {

        if (progresso == null) {
            throw new IllegalArgumentException(
                    "Progresso de leitura nao encontrado.");
        }

        progresso.setConcluido(true);

        repository.salvar(progresso);
    }

    // Lista os registros da biblioteca
    public List<ProgressoLeitura> listarBiblioteca(
            Usuario usuario) {

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "Usuario nao informado.");
        }

        return repository.buscarPorUsuario(usuario.getId());
    }
}
