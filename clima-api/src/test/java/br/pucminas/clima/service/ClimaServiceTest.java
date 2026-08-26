package br.pucminas.clima.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.pucminas.clima.client.OpenMeteoClient;
import br.pucminas.clima.config.CidadeProperties;
import br.pucminas.clima.dto.ClimaResponse;
import br.pucminas.clima.dto.OpenMeteoResponse;
import br.pucminas.clima.exception.DadosIndisponiveisException;

class ClimaServiceTest {

    private OpenMeteoClient client;
    private ClimaService service;

    @BeforeEach
    void preparar() {
        client = mock(OpenMeteoClient.class);

        CidadeProperties cidade = new CidadeProperties(
                "Belo Horizonte", "MG", "Brasil", -19.9167, -43.9345, "America/Sao_Paulo");

        service = new ClimaService(client, cidade);
    }

    @Test
    @DisplayName("Deve converter a resposta da API externa no contrato da nossa API")
    void deveConverterRespostaDaApiExterna() {
        when(client.buscarClimaAtual()).thenReturn(respostaCompleta());

        ClimaResponse resultado = service.consultarClimaAtual();

        assertThat(resultado.localizacao().cidade()).isEqualTo("Belo Horizonte");
        assertThat(resultado.localizacao().estado()).isEqualTo("MG");
        assertThat(resultado.temperatura().atual()).isEqualTo(25.3);
        assertThat(resultado.temperatura().maxima()).isEqualTo(28.9);
        assertThat(resultado.temperatura().minima()).isEqualTo(15.2);
        assertThat(resultado.temperatura().unidade()).isEqualTo("\u00B0C");
        assertThat(resultado.umidade().valor()).isEqualTo(45);
        assertThat(resultado.vento().velocidade()).isEqualTo(12.4);
        assertThat(resultado.vento().direcaoCardeal()).isEqualTo("Sudeste");
        assertThat(resultado.condicao().descricao()).isEqualTo("Predominantemente limpo");
        assertThat(resultado.dataHoraConsulta()).isNotNull();
    }

    @Test
    @DisplayName("Deve lançar erro quando a API externa responder sem o bloco de dados atuais")
    void deveFalharQuandoNaoHouverDadosAtuais() {
        OpenMeteoResponse semDados = new OpenMeteoResponse(
                -19.9167, -43.9345, "America/Sao_Paulo", -10800, 852.0, null, null);

        when(client.buscarClimaAtual()).thenReturn(semDados);

        assertThatThrownBy(() -> service.consultarClimaAtual())
                .isInstanceOf(DadosIndisponiveisException.class);
    }

    @Test
    @DisplayName("Deve funcionar mesmo sem as temperaturas máxima e mínima")
    void deveFuncionarSemDadosDiarios() {
        OpenMeteoResponse semDiario = new OpenMeteoResponse(
                -19.9167, -43.9345, "America/Sao_Paulo", -10800, 852.0,
                respostaCompleta().current(), null);

        when(client.buscarClimaAtual()).thenReturn(semDiario);

        ClimaResponse resultado = service.consultarClimaAtual();

        assertThat(resultado.temperatura().atual()).isEqualTo(25.3);
        assertThat(resultado.temperatura().maxima()).isNull();
        assertThat(resultado.temperatura().minima()).isNull();
    }

    private OpenMeteoResponse respostaCompleta() {
        OpenMeteoResponse.Current atual = new OpenMeteoResponse.Current(
                "2026-08-26T14:00", 25.3, 45, 24.1, 1, 12.4, 130);

        OpenMeteoResponse.Daily diario = new OpenMeteoResponse.Daily(
                List.of("2026-08-26"), List.of(28.9), List.of(15.2));

        return new OpenMeteoResponse(
                -19.9167, -43.9345, "America/Sao_Paulo", -10800, 852.0, atual, diario);
    }
}
