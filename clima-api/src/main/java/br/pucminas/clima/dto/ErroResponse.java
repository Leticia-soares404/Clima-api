package br.pucminas.clima.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * Formato unico de erro devolvido pela API, para o cliente nao receber
 * uma stacktrace ou o HTML padrao de erro do servidor.
 */
public record ErroResponse(
        int status,
        String erro,
        String mensagem,
        String caminho,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime dataHora
) {
}
