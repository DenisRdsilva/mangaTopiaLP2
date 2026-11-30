package repository.dados;

import models.usuario.Usuario;
import repository.BancoDadosMemoria;
import repository.IRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioRepository implements IRepository<Usuario, String> {

    private final BancoDadosMemoria banco;

    public UsuarioRepository(BancoDadosMemoria banco) {
        this.banco = banco;
    }

    @Override
    public void salvar(Usuario usuario) {
        if (usuario == null)
            throw new IllegalArgumentException("Usuário não pode ser nulo.");

        List<Usuario> lista = banco.getUsuarios();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId().equals(usuario.getId())) {
                lista.set(i, usuario);   // já existe: atualiza
                return;
            }
        }
        lista.add(usuario);              // não existe: adiciona
    }

    @Override
    public Optional<Usuario> buscarPorId(String id) {
        return banco.getUsuarios().stream()
                .filter(u -> u.getId().equals(id))
                .findFirst();
    }

    public Optional<Usuario> buscarPorEmail(String email) {
        if (email == null) return Optional.empty();
        String procurado = email.trim().toLowerCase();
        return banco.getUsuarios().stream()
                .filter(u -> u.getEmail().equals(procurado))
                .findFirst();
    }

    @Override
    public List<Usuario> listarTodos() {
        return new ArrayList<>(banco.getUsuarios());
    }

    @Override
    public void remover(String id) {
        banco.getUsuarios().removeIf(u -> u.getId().equals(id));
    }
}