package mangaTopiaLP2.repository;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import mangaTopiaLP2.exception.FalhaPersistenciaException;

/**
 * Lê e grava o BancoDadosMemoria em arquivo (Requisito h).
 *
 * Gravação segura (Risco 3):
 *   1) grava tudo em "arquivo.tmp"
 *   2) copia o arquivo bom atual para "arquivo.bak"
 *   3) só então troca o .tmp pelo arquivo principal
 * Se faltar energia no meio, o arquivo principal antigo continua inteiro.
 */
public class PersistenciaArquivo {

    private PersistenciaArquivo() { }

    public static synchronized void salvarDados(BancoDadosMemoria banco, String caminho) {
        Path principal = Path.of(caminho);
        Path temporario = Path.of(caminho + ".tmp");
        Path backup = Path.of(caminho + ".bak");

        try {
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temporario))) {
                out.writeObject(banco);
            }
            if (Files.exists(principal)) {
                Files.copy(principal, backup, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.move(temporario, principal, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new FalhaPersistenciaException("Não foi possível salvar os dados: " + e.getMessage(), e);
        }
    }

    public static synchronized BancoDadosMemoria carregarDados(String caminho) {
        Path principal = Path.of(caminho);
        Path backup = Path.of(caminho + ".bak");

        if (!Files.exists(principal) && !Files.exists(backup)) {
            return new BancoDadosMemoria(); // primeira execução
        }

        try {
            return ler(principal);
        } catch (FalhaPersistenciaException erroPrincipal) {
            System.err.println("[Aviso] Arquivo principal ilegível. Tentando o backup...");
            try {
                return ler(backup);
            } catch (FalhaPersistenciaException erroBackup) {
                System.err.println("[Aviso] Backup também ilegível. Iniciando com dados vazios.");
                return new BancoDadosMemoria();
            }
        }
    }

    private static BancoDadosMemoria ler(Path arquivo) {
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(arquivo))) {
            return (BancoDadosMemoria) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new FalhaPersistenciaException("Não foi possível ler " + arquivo + ": " + e.getMessage(), e);
        }
    }
}
