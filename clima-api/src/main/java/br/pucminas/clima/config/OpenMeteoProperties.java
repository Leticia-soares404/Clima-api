package br.pucminas.clima.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuracao de acesso a API externa (prefixo "openmeteo").
 *
 * A Open-Meteo nao exige chave para o uso gratuito, mas o campo {@code apiKey}
 * fica disponivel para o caso de troca por um servico que exija autenticacao
 * (WeatherAPI, OpenWeather, Tomorrow.io). O valor nunca aparece no codigo-fonte:
 * vem do application.properties, que por sua vez le a variavel de ambiente.
 */
@ConfigurationProperties(prefix = "openmeteo")
public record OpenMeteoProperties(
        String baseUrl,
        String apiKey,
        int timeoutSegundos
) {

    public boolean possuiApiKey() {
        return apiKey != null && !apiKey.isBlank();
    }
}
