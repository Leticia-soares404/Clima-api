package br.pucminas.clima.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class UtilitariosTest {

    @ParameterizedTest
    @CsvSource({
            "0, Norte",
            "45, Nordeste",
            "90, Leste",
            "135, Sudeste",
            "180, Sul",
            "225, Sudoeste",
            "270, Oeste",
            "315, Noroeste",
            "355, Norte"
    })
    @DisplayName("Deve converter graus para o ponto cardeal correspondente")
    void deveConverterDirecaoDoVento(int graus, String esperado) {
        assertThat(DirecaoVentoUtil.converter(graus)).isEqualTo(esperado);
    }

    @Test
    @DisplayName("Deve retornar nulo quando a direção do vento não for informada")
    void deveRetornarNuloSemDirecao() {
        assertThat(DirecaoVentoUtil.converter(null)).isNull();
    }

    @Test
    @DisplayName("Deve traduzir os códigos WMO conhecidos")
    void deveTraduzirCodigosConhecidos() {
        assertThat(CodigoTempoUtil.descrever(0)).isEqualTo("Ceu limpo");
        assertThat(CodigoTempoUtil.descrever(61)).isEqualTo("Chuva fraca");
        assertThat(CodigoTempoUtil.descrever(95)).isEqualTo("Trovoada");
    }

    @Test
    @DisplayName("Deve usar descrição padrão para código desconhecido ou ausente")
    void deveUsarDescricaoPadrao() {
        assertThat(CodigoTempoUtil.descrever(999)).isEqualTo("Condicao nao identificada");
        assertThat(CodigoTempoUtil.descrever(null)).isEqualTo("Condicao nao identificada");
    }
}
