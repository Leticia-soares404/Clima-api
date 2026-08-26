package br.pucminas.clima.exception;

/**
 * A API externa respondeu, mas sem os dados meteorologicos esperados
 * (corpo vazio, bloco "current" ausente etc.).
 */
public class DadosIndisponiveisException extends RuntimeException {

    public DadosIndisponiveisException(String mensagem) {
        super(mensagem);
    }
}
