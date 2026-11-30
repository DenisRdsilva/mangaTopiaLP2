package models.leitura;

import java.time.LocalDateTime;

import models.usuario.Usuario;
import models.catalogo.Manga;
import models.catalogo.CapituloDigital;

public class ProgressoLeitura {

    private int id;
    private Usuario usuario;
    private Manga manga;
    private CapituloDigital capitulo;
    private int paginaAtual;
    private boolean concluido;
    private LocalDateTime dataAtualizacao;

    public ProgressoLeitura(int id, Usuario usuario, Manga manga,
                           CapituloDigital capitulo,
                           int paginaAtual, boolean concluido) {

        this.id = id;
        this.usuario = usuario;
        this.manga = manga;
        this.capitulo = capitulo;
        this.paginaAtual = paginaAtual;
        this.concluido = concluido;
        this.dataAtualizacao = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Manga getManga() {
        return manga;
    }

    public CapituloDigital getCapitulo() {
        return capitulo;
    }

    public int getPaginaAtual() {
        return paginaAtual;
    }

    public boolean isConcluido() {
        return concluido;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    public void setCapitulo(CapituloDigital capitulo) {
        this.capitulo = capitulo;
        atualizarData();
    }

    public void setPaginaAtual(int paginaAtual) {
        this.paginaAtual = paginaAtual;
        atualizarData();
    }

    public void setConcluido(boolean concluido) {
        this.concluido = concluido;
        atualizarData();
    }

    private void atualizarData() {
        this.dataAtualizacao = LocalDateTime.now();
    }
}