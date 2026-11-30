package mangaTopiaLP2.models.usuario;

import mangaTopiaLP2.exception.usuario.FaixaEtariaIncompativelException;
import mangaTopiaLP2.models.enums.PerfilUsuario;

import java.time.LocalDate;
import java.time.Period;

public class Leitor extends Usuario {
    private static final long serialVersionUID = 1L;

    private LocalDate dataNascimento;
    private int pontosRecompensa;
    // private Assinatura assinatura;  // Gabriel: descomentar quando a classe existir

    public Leitor(String id, String nome, String email, String senha, LocalDate dataNascimento) {
        super(id, nome, email, senha);
        if (dataNascimento == null || dataNascimento.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Data de nascimento inválida.");
        this.dataNascimento = dataNascimento;
        this.pontosRecompensa = 0;
    }

    @Override
    public PerfilUsuario getPerfil() {
        return PerfilUsuario.LEITOR;
    }

    public LocalDate getDataNascimento() { return dataNascimento; }

    public int getIdade() {
        return Period.between(dataNascimento, LocalDate.now()).getYears();
    }

    public int getPontosRecompensa() { return pontosRecompensa; }

    public void adicionarPontos(int pontos) {
        if (pontos <= 0)
            throw new IllegalArgumentException("Pontos devem ser positivos.");
        pontosRecompensa += pontos;
    }

    // Sintia e Dênis chamam isto antes de liberar leitura ou compra
    public void verificarFaixaEtaria(int classificacaoIndicativa) {
        if (getIdade() < classificacaoIndicativa)
            throw new FaixaEtariaIncompativelException(getIdade(), classificacaoIndicativa);
    }
}