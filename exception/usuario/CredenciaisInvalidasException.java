package exception.usuario;

import exception.MangaTopiaException;

public class CredenciaisInvalidasException extends MangaTopiaException {
    public CredenciaisInvalidasException() {
        super("E-mail ou senha inválidos.");
    }
}