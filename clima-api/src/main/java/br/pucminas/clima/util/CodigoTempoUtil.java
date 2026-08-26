package br.pucminas.clima.util;

import java.util.Map;

/**
 * A Open-Meteo devolve a condicao do tempo como um codigo numerico do padrao WMO 4677.
 * Esta classe traduz o codigo para uma descricao legivel em portugues.
 */
public final class CodigoTempoUtil {

    private static final String DESCRICAO_PADRAO = "Condicao nao identificada";

    private static final Map<Integer, String> DESCRICOES = Map.ofEntries(
            Map.entry(0, "Ceu limpo"),
            Map.entry(1, "Predominantemente limpo"),
            Map.entry(2, "Parcialmente nublado"),
            Map.entry(3, "Nublado"),
            Map.entry(45, "Nevoeiro"),
            Map.entry(48, "Nevoeiro com deposicao de gelo"),
            Map.entry(51, "Garoa fraca"),
            Map.entry(53, "Garoa moderada"),
            Map.entry(55, "Garoa intensa"),
            Map.entry(56, "Garoa congelante fraca"),
            Map.entry(57, "Garoa congelante intensa"),
            Map.entry(61, "Chuva fraca"),
            Map.entry(63, "Chuva moderada"),
            Map.entry(65, "Chuva forte"),
            Map.entry(66, "Chuva congelante fraca"),
            Map.entry(67, "Chuva congelante forte"),
            Map.entry(71, "Neve fraca"),
            Map.entry(73, "Neve moderada"),
            Map.entry(75, "Neve forte"),
            Map.entry(77, "Graos de neve"),
            Map.entry(80, "Pancadas de chuva fracas"),
            Map.entry(81, "Pancadas de chuva moderadas"),
            Map.entry(82, "Pancadas de chuva fortes"),
            Map.entry(85, "Pancadas de neve fracas"),
            Map.entry(86, "Pancadas de neve fortes"),
            Map.entry(95, "Trovoada"),
            Map.entry(96, "Trovoada com granizo fraco"),
            Map.entry(99, "Trovoada com granizo forte")
    );

    private CodigoTempoUtil() {
    }

    public static String descrever(Integer codigo) {
        if (codigo == null) {
            return DESCRICAO_PADRAO;
        }
        return DESCRICOES.getOrDefault(codigo, DESCRICAO_PADRAO);
    }
}
