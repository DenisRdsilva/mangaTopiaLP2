package mangaTopiaLP2.models.usuario;

import mangaTopiaLP2.models.enums.PerfilUsuario;

public class Administrador extends Usuario {
    private static final long serialVersionUID = 1L;

    private String codigoAcesso;   // suposição: confirmar o significado com o grupo
    private int nivelPermissao;

    public Administrador(String id, String nome, String email, String senha,
                         String codigoAcesso, int nivelPermissao) {
        super(id, nome, email, senha);
        this.codigoAcesso = codigoAcesso;
        setNivelPermissao(nivelPermissao);
    }

    @Override
    public PerfilUsuario getPerfil() {
        return PerfilUsuario.ADMINISTRADOR;
    }

    public String getCodigoAcesso() { return codigoAcesso; }
    public int getNivelPermissao() { return nivelPermissao; }

    public void setNivelPermissao(int nivelPermissao) {
        if (nivelPermissao < 1)
            throw new IllegalArgumentException("Nível de permissão deve ser no mínimo 1.");
        this.nivelPermissao = nivelPermissao;
    }
}