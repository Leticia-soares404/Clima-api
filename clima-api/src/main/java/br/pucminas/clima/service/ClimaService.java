package br.pucminas.clima.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import br.pucminas.clima.client.OpenMeteoClient;
import br.pucminas.clima.config.CidadeProperties;
import br.pucminas.clima.dto.ClimaResponse;
import br.pucminas.clima.dto.OpenMeteoResponse;
import br.pucminas.clima.exception.DadosIndisponiveisException;
import br.pucminas.clima.util.CodigoTempoUtil;
import br.pucminas.clima.util.DirecaoVentoUtil;

/**
 * Camada de negocio: valida o que veio da API externa e converte
 * a resposta crua no contrato da nossa API.
 */
@Service
public class ClimaService {

    private static final Logger log = LoggerFactory.getLogger(ClimaService.class);

    private static final String FONTE = "Open-Meteo (https://open-meteo.com)";
    // \u00B0 e o simbolo de grau. O escape evita problemas caso o arquivo
    // seja aberto ou compilado com uma codificacao diferente de UTF-8.
    private static final String UNIDADE_TEMPERATURA = "\u00B0C";
    private static final String UNIDADE_UMIDADE = "%";
    private static final String UNIDADE_VENTO = "km/h";

    private final OpenMeteoClient client;
    private final CidadeProperties cidade;

    public ClimaService(OpenMeteoClient client, CidadeProperties cidade) {
        this.client = client;
        this.cidade = cidade;
    }

    public ClimaResponse consultarClimaAtual() {
        OpenMeteoResponse resposta = client.buscarClimaAtual();

        validar(resposta);

        OpenMeteoResponse.Current atual = resposta.current();

        ClimaResponse climaResponse = new ClimaResponse(
                montarLocalizacao(resposta),
                LocalDateTime.now(ZoneId.of(cidade.fusoHorario())),
                converterHorarioObservacao(atual.time()),
                montarTemperatura(atual, resposta.daily()),
                new ClimaResponse.Umidade(atual.umidade(), UNIDADE_UMIDADE),
                montarVento(atual),
                new ClimaResponse.CondicaoTempo(
                        atual.codigoTempo(),
                        CodigoTempoUtil.descrever(atual.codigoTempo())
                ),
                FONTE
        );

        log.info("Clima de {} obtido com sucesso: {}°C, {}",
                cidade.nome(), atual.temperatura(), climaResponse.condicao().descricao());

        return climaResponse;
    }

    /**
     * A API pode responder com sucesso e ainda assim nao trazer os dados.
     * Melhor descobrir aqui do que devolver um JSON cheio de "null" ao cliente.
     */
    private void validar(OpenMeteoResponse resposta) {
        if (resposta == null) {
            throw new DadosIndisponiveisException("A API de clima retornou uma resposta vazia.");
        }

        if (resposta.current() == null) {
            throw new DadosIndisponiveisException(
                    "A API de clima nao retornou as informacoes de condicoes atuais.");
        }

        if (resposta.current().temperatura() == null) {
            throw new DadosIndisponiveisException(
                    "A temperatura atual nao foi disponibilizada pela API de clima.");
        }
    }

    private ClimaResponse.Localizacao montarLocalizacao(OpenMeteoResponse resposta) {
        return new ClimaResponse.Localizacao(
                cidade.nome(),
                cidade.estado(),
                cidade.pais(),
                // Preferimos as coordenadas confirmadas pela API; se faltarem, usamos as configuradas.
                resposta.latitude() != null ? resposta.latitude() : cidade.latitude(),
                resposta.longitude() != null ? resposta.longitude() : cidade.longitude(),
                resposta.timezone() != null ? resposta.timezone() : cidade.fusoHorario()
        );
    }

    private ClimaResponse.Temperatura montarTemperatura(OpenMeteoResponse.Current atual,
                                                        OpenMeteoResponse.Daily diario) {
        return new ClimaResponse.Temperatura(
                atual.temperatura(),
                atual.sensacaoTermica(),
                primeiroValor(diario == null ? null : diario.temperaturaMaxima()),
                primeiroValor(diario == null ? null : diario.temperaturaMinima()),
                UNIDADE_TEMPERATURA
        );
    }

    private ClimaResponse.Vento montarVento(OpenMeteoResponse.Current atual) {
        return new ClimaResponse.Vento(
                atual.velocidadeVento(),
                UNIDADE_VENTO,
                atual.direcaoVento(),
                DirecaoVentoUtil.converter(atual.direcaoVento())
        );
    }

    /**
     * O bloco "daily" vem como listas paralelas. Como pedimos apenas 1 dia
     * de previsao, o dado de hoje esta sempre na primeira posicao.
     */
    private Double primeiroValor(List<Double> valores) {
        if (valores == null || valores.isEmpty()) {
            return null;
        }
        return valores.get(0);
    }

    /**
     * A Open-Meteo devolve o horario no formato ISO local (ex.: 2026-08-26T14:00),
     * ja convertido para o fuso solicitado.
     */
    private LocalDateTime converterHorarioObservacao(String horario) {
        if (horario == null || horario.isBlank()) {
            return null;
        }

        try {
            return LocalDateTime.parse(horario);
        } catch (DateTimeParseException ex) {
            log.warn("Horario de observacao em formato inesperado: {}", horario);
            return null;
        }
    }
}
