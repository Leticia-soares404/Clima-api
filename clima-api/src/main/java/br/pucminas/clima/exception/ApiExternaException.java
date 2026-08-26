package br.pucminas.clima.exception;

/**
 * Falha na comunicacao com a API externa de clima:
 * timeout, servico fora do ar, retorno 4xx/5xx.
 */
public class ApiExternaException extends RuntimeException {

    public ApiExternaException(String mensagem) {
        super(mensagem);
    }

    public ApiExternaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
