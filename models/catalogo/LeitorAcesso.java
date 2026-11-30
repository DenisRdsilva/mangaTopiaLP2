package models.catalogo;

// Interface que define quais informações o módulo de catálogo precisa consultar sobre um leitor.
public interface LeitorAcesso {

    // Retorna o identificador do leitor.
    int getId();


    // Informa se o leitor possui assinatura ativa.
    boolean possuiAssinaturaAtiva();


    // Informa se o leitor já adquiriu determinado capítulo. Recebe o ID do capítulo como parâmetro.
    boolean possuiCapituloAdquirido(int idCapitulo);
}

