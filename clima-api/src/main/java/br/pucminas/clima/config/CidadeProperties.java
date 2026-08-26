package br.pucminas.clima.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Dados da cidade consultada, lidos do application.properties (prefixo "clima.cidade").
 * Deixar isso em configuracao evita coordenadas "chumbadas" no codigo.
 */
@ConfigurationProperties(prefix = "clima.cidade")
public record CidadeProperties(
        String nome,
        String estado,
        String pais,
        Double latitude,
        Double longitude,
        String fusoHorario
) {
}
