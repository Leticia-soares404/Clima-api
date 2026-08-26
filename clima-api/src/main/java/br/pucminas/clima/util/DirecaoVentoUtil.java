package br.pucminas.clima.util;

/**
 * Converte a direcao do vento em graus (0 a 360) para o ponto cardeal
 * correspondente, usando a rosa dos ventos de 16 pontos.
 * Cada setor cobre 22,5 graus.
 */
public final class DirecaoVentoUtil {

    private static final String[] PONTOS = {
            "Norte", "Nor-nordeste", "Nordeste", "Les-nordeste",
            "Leste", "Les-sudeste", "Sudeste", "Su-sudeste",
            "Sul", "Su-sudoeste", "Sudoeste", "Oes-sudoeste",
            "Oeste", "Oes-noroeste", "Noroeste", "Nor-noroeste"
    };

    private DirecaoVentoUtil() {
    }

    public static String converter(Integer graus) {
        if (graus == null) {
            return null;
        }

        // Dividindo por 22,5 e arredondando, o valor cai no setor mais proximo.
        // O "% PONTOS.length" final trata o caso de 348,75 a 360 graus, que volta para o Norte.
        int indice = (int) Math.round((graus % 360) / 22.5) % PONTOS.length;

        return PONTOS[indice];
    }
}
