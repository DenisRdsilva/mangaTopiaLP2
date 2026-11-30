package service.autenticacao;

import exception.MangaTopiaException;
import exception.usuario.CredenciaisInvalidasException;
import models.enums.PerfilUsuario;
import models.usuario.Leitor;
import models.usuario.Usuario;
import repository.dados.UsuarioRepository;

import java.time.LocalDate;
import java.util.UUID;

public class AutenticacaoService {

    private final UsuarioRepository usuarioRepo;
    private Usuario usuarioLogado;

    public AutenticacaoService(UsuarioRepository usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    public Leitor cadastrarLeitor(String nome, String email, String senha, LocalDate dataNascimento) {
        if (usuarioRepo.buscarPorEmail(email).isPresent())
            throw new MangaTopiaException("Já existe um usuário cadastrado com este e-mail.");

        String id = "LEI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Leitor leitor = new Leitor(id, nome, email, senha, dataNascimento);
        usuarioRepo.salvar(leitor);
        return leitor;
    }

    public Usuario login(String email, String senha) {
        Usuario usuario = usuarioRepo.buscarPorEmail(email)
                .orElseThrow(CredenciaisInvalidasException::new);

        if (!usuario.senhaConfere(senha))
            throw new CredenciaisInvalidasException();

        usuarioLogado = usuario;
        return usuario;
    }

    public void logout() {
        usuarioLogado = null;
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public boolean estaLogado() {
        return usuarioLogado != null;
    }

    public Usuario exigirLogin() {
        if (usuarioLogado == null)
            throw new MangaTopiaException("É necessário fazer login para continuar.");
        return usuarioLogado;
    }

    public void exigirAdministrador() {
        if (exigirLogin().getPerfil() != PerfilUsuario.ADMINISTRADOR)
            throw new MangaTopiaException("Acesso restrito a administradores.");
    }

    public void alterarSenha(String senhaAtual, String novaSenha) {
        Usuario usuario = exigirLogin();
        if (!usuario.senhaConfere(senhaAtual))
            throw new CredenciaisInvalidasException();
        usuario.alterarSenha(novaSenha);
        usuarioRepo.salvar(usuario);
    }
}
