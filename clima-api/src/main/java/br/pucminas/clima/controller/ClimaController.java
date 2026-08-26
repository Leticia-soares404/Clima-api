package br.pucminas.clima.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.clima.dto.ClimaResponse;
import br.pucminas.clima.service.ClimaService;

/**
 * Camada de entrada da API. Nao tem regra de negocio: apenas recebe a
 * requisicao, delega para o service e devolve a resposta em JSON.
 */
@RestController
@RequestMapping("/clima")
public class ClimaController {

    private final ClimaService climaService;

    public ClimaController(ClimaService climaService) {
        this.climaService = climaService;
    }

    /**
     * GET /clima
     * Retorna as condicoes meteorologicas atuais da cidade configurada.
     */
    @GetMapping
    public ResponseEntity<ClimaResponse> consultarClima() {
        return ResponseEntity.ok(climaService.consultarClimaAtual());
    }

    /**
     * GET /clima/belo-horizonte
     * Rota nomeada, conforme sugerido no enunciado. Aponta para o mesmo recurso.
     */
    @GetMapping("/belo-horizonte")
    public ResponseEntity<ClimaResponse> consultarClimaBeloHorizonte() {
        return ResponseEntity.ok(climaService.consultarClimaAtual());
    }
}
