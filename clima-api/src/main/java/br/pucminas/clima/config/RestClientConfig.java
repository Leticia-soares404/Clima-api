package br.pucminas.clima.config;

import java.time.Duration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Monta o cliente HTTP usado para falar com a API externa.
 * Os timeouts sao importantes: sem eles, uma indisponibilidade do servico
 * externo deixaria a nossa API pendurada esperando resposta.
 */
@Configuration
public class RestClientConfig {

    @Bean
    public RestClient openMeteoRestClient(RestClient.Builder builder, OpenMeteoProperties propriedades) {
        Duration timeout = Duration.ofSeconds(propriedades.timeoutSegundos());

        SimpleClientHttpRequestFactory fabrica = new SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(timeout);
        fabrica.setReadTimeout(timeout);

        return builder
                .baseUrl(propriedades.baseUrl())
                .requestFactory(fabrica)
                .build();
    }
}
