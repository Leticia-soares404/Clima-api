package br.pucminas.clima.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Contrato da NOSSA API. E independente do formato devolvido pela API externa:
 * se um dia trocarmos a Open-Meteo pela OpenWeather, quem consome o endpoint
 * nao precisa mudar nada.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ClimaResponse(
        Localizacao localizacao,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
        LocalDateTime dataHoraConsulta,

        @JsonFormat(pattern = "dd/MM/yyyy HH:mm")
        LocalDateTime dataHoraObservacao,

        Temperatura temperatura,
        Umidade umidade,
        Vento vento,
        CondicaoTempo condicao,
        String fonte
) {

    public record Localizacao(
            String cidade,
            String estado,
            String pais,
            Double latitude,
            Double longitude,
            String fusoHorario
    ) {
    }

    public record Temperatura(
            Double atual,
            Double sensacaoTermica,
            Double maxima,
            Double minima,
            String unidade
    ) {
    }

    public record Umidade(
            Integer valor,
            String unidade
    ) {
    }

    public record Vento(
            Double velocidade,
            String unidadeVelocidade,
            Integer direcaoGraus,
            String direcaoCardeal
    ) {
    }

    public record CondicaoTempo(
            Integer codigo,
            String descricao
    ) {
    }
}
