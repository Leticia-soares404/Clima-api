package br.pucminas.clima.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Espelha a resposta crua da API Open-Meteo.
 * As chaves originais vem em snake_case e em ingles, por isso o @JsonProperty.
 * O @JsonIgnoreProperties evita que a aplicacao quebre caso a API externa
 * passe a devolver campos novos.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record OpenMeteoResponse(
        Double latitude,
        Double longitude,
        String timezone,
        @JsonProperty("utc_offset_seconds") Integer deslocamentoUtcSegundos,
        Double elevation,
        Current current,
        Daily daily
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Current(
            String time,
            @JsonProperty("temperature_2m") Double temperatura,
            @JsonProperty("relative_humidity_2m") Integer umidade,
            @JsonProperty("apparent_temperature") Double sensacaoTermica,
            @JsonProperty("weather_code") Integer codigoTempo,
            @JsonProperty("wind_speed_10m") Double velocidadeVento,
            @JsonProperty("wind_direction_10m") Integer direcaoVento
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Daily(
            List<String> time,
            @JsonProperty("temperature_2m_max") List<Double> temperaturaMaxima,
            @JsonProperty("temperature_2m_min") List<Double> temperaturaMinima
    ) {
    }
}
