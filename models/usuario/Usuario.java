package mangaTopiaLP2.models.usuario;

import mangaTopiaLP2.models.enums.PerfilUsuario;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public abstract class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String nome;
    private String email;
    private String senhaHash;

    protected Usuario(String id, String nome, String email, String senha) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Id não pode ser vazio.");
        this.id = id;
        setNome(nome);
        setEmail(email);
        alterarSenha(senha);
    }

    // Cada filha (Leitor, Administrador) define o seu
    public abstract PerfilUsuario getPerfil();

    public boolean senhaConfere(String senha) {
        return senha != null && senhaHash.equals(gerarHash(senha));
    }

    public void alterarSenha(String novaSenha) {
        if (novaSenha == null || novaSenha.length() < 6)
            throw new IllegalArgumentException("Senha deve ter ao menos 6 caracteres.");
        this.senhaHash = gerarHash(novaSenha);
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank())
            throw new IllegalArgumentException("Nome não pode ser vazio.");
        this.nome = nome.trim();
    }

    public void setEmail(String email) {
        if (email == null || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
            throw new IllegalArgumentException("E-mail inválido.");
        this.email = email.trim().toLowerCase();
    }

    private static String gerarHash(String senha) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256")
                    .digest(senha.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}