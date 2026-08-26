package br.pucminas.clima.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import br.pucminas.clima.config.CidadeProperties;
import br.pucminas.clima.config.OpenMeteoProperties;
import br.pucminas.clima.dto.OpenMeteoResponse;
import br.pucminas.clima.exception.ApiExternaException;

/**
 * Unica classe que conhece os detalhes da API externa (URL, nomes de parametros,
 * formato de resposta). Isolando isso aqui, trocar de provedor de clima
 * significa mexer em um arquivo so.
 */
@Component
public class OpenMeteoClient {

    private static final Logger log = LoggerFactory.getLogger(OpenMeteoClient.class);

    private static final String CAMPOS_ATUAIS =
            "temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m,wind_direction_10m";
    private static final String CAMPOS_DIARIOS =
            "temperature_2m_max,temperature_2m_min";

    private final RestClient restClient;
    private final CidadeProperties cidade;
    private final OpenMeteoProperties propriedades;

    public OpenMeteoClient(RestClient openMeteoRestClient,
                           CidadeProperties cidade,
                           OpenMeteoProperties propriedades) {
        this.restClient = openMeteoRestClient;
        this.cidade = cidade;
        this.propriedades = propriedades;
    }

    /**
     * Busca o clima atual da cidade configurada.
     *
     * @throws ApiExternaException se o servico externo falhar, expirar o tempo
     *                             de resposta ou devolver status de erro.
     */
    public OpenMeteoResponse buscarClimaAtual() {
        log.info("Consultando clima de {} ({}, {})", cidade.nome(), cidade.latitude(), cidade.longitude());

        try {
            return restClient.get()
                    .uri(uriBuilder -> {
                        uriBuilder
                                .queryParam("latitude", cidade.latitude())
                                .queryParam("longitude", cidade.longitude())
                                .queryParam("current", CAMPOS_ATUAIS)
                                .queryParam("daily", CAMPOS_DIARIOS)
                                .queryParam("timezone", cidade.fusoHorario())
                                .queryParam("forecast_days", 1);

                        // A Open-Meteo gratuita nao exige chave. O bloco abaixo mantem
                        // o codigo pronto caso o provedor seja trocado por um que exija.
                        if (propriedades.possuiApiKey()) {
                            uriBuilder.queryParam("apikey", propriedades.apiKey());
                        }

                        return uriBuilder.build();
                    })
                    .retrieve()
                    .onStatus(status -> status.isError(), (requisicao, resposta) -> {
                        throw new ApiExternaException(
                                "A API de clima respondeu com status " + resposta.getStatusCode().value() + "."
                        );
                    })
                    .body(OpenMeteoResponse.class);

        } catch (ResourceAccessException ex) {
            // Timeout, DNS, falta de conexao.
            throw new ApiExternaException(
                    "Nao foi possivel conectar ao servico de clima. Verifique a conexao e tente novamente.", ex);

        } catch (ApiExternaException ex) {
            throw ex;

        } catch (RestClientException ex) {
            // Inclui falha ao desserializar a resposta.
            throw new ApiExternaException("Falha ao consumir a API de clima: " + ex.getMessage(), ex);
        }
    }
}
