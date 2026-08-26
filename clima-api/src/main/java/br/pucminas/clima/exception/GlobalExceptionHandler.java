package br.pucminas.clima.exception;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import br.pucminas.clima.dto.ErroResponse;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Centraliza o tratamento de erros. Sem isso, uma falha na API externa
 * chegaria ao cliente como um 500 generico e sem explicacao.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 503 - o problema nao e do cliente nem da nossa aplicacao,
     * e do servico externo. Faz sentido pedir para tentar de novo depois.
     */
    @ExceptionHandler(ApiExternaException.class)
    public ResponseEntity<ErroResponse> tratarApiExterna(ApiExternaException ex, HttpServletRequest requisicao) {
        log.error("Falha ao consultar a API externa de clima: {}", ex.getMessage(), ex);

        return montar(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Servico de clima indisponivel",
                ex.getMessage(),
                requisicao
        );
    }

    /**
     * 502 - a resposta chegou, mas veio incompleta ou fora do formato esperado.
     */
    @ExceptionHandler(DadosIndisponiveisException.class)
    public ResponseEntity<ErroResponse> tratarDadosIndisponiveis(DadosIndisponiveisException ex,
                                                                 HttpServletRequest requisicao) {
        log.warn("Resposta da API externa sem os dados esperados: {}", ex.getMessage());

        return montar(
                HttpStatus.BAD_GATEWAY,
                "Dados meteorologicos indisponiveis",
                ex.getMessage(),
                requisicao
        );
    }

    /**
     * 404 - rota inexistente. Sem este metodo, a excecao cairia no handler
     * generico abaixo e um endereco errado viraria "erro interno".
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErroResponse> tratarRotaInexistente(NoResourceFoundException ex,
                                                              HttpServletRequest requisicao) {
        return montar(
                HttpStatus.NOT_FOUND,
                "Recurso nao encontrado",
                "O endereco solicitado nao existe. Use GET /clima ou GET /clima/belo-horizonte.",
                requisicao
        );
    }

    /**
     * Rede de seguranca para qualquer erro nao previsto.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> tratarErroInesperado(Exception ex, HttpServletRequest requisicao) {
        log.error("Erro inesperado ao processar a requisicao", ex);

        return montar(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno",
                "Nao foi possivel processar a requisicao. Tente novamente em instantes.",
                requisicao
        );
    }

    private ResponseEntity<ErroResponse> montar(HttpStatus status, String erro, String mensagem,
                                                HttpServletRequest requisicao) {
        ErroResponse corpo = new ErroResponse(
                status.value(),
                erro,
                mensagem,
                requisicao.getRequestURI(),
                LocalDateTime.now()
        );

        return ResponseEntity.status(status).body(corpo);
    }
}
