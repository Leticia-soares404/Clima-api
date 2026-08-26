# clima-api

API REST em Spring Boot que consulta as condições meteorológicas de **Belo Horizonte - MG** em um serviço externo, processa a resposta e disponibiliza os dados em um endpoint próprio.

---

## Tecnologias

| Item | Versão |
|---|---|
| Java | 21 |
| Spring Boot | 3.5.5 |
| Cliente HTTP | `RestClient` (Spring Framework 6) |
| API externa | [Open-Meteo](https://open-meteo.com) |
| Build | Maven |

**Por que Open-Meteo:** é gratuita, não exige API Key para uso não comercial e não impõe limite de requisições no plano aberto — ou seja, o projeto roda em qualquer máquina sem cadastro prévio. Ainda assim, o projeto está preparado para receber uma chave (ver seção *Configuração da API Key*).

---

## Como executar

```bash
# na raiz do projeto
mvn spring-boot:run
```

Ou gerando o `.jar`:

```bash
mvn clean package
java -jar target/clima-api-1.0.0.jar
```

A aplicação sobe em `http://localhost:8080`.

---

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/clima` | Condições meteorológicas atuais da cidade configurada |
| `GET` | `/clima/belo-horizonte` | Mesma consulta, com rota nomeada |

### Testando

```bash
curl http://localhost:8080/clima
curl http://localhost:8080/clima/belo-horizonte
```

### Exemplo de resposta (`200 OK`)

```json
{
  "localizacao": {
    "cidade": "Belo Horizonte",
    "estado": "MG",
    "pais": "Brasil",
    "latitude": -19.916668,
    "longitude": -43.933334,
    "fusoHorario": "America/Sao_Paulo"
  },
  "dataHoraConsulta": "26/08/2026 14:07:32",
  "dataHoraObservacao": "26/08/2026 14:00",
  "temperatura": {
    "atual": 25.3,
    "sensacaoTermica": 24.1,
    "maxima": 28.9,
    "minima": 15.2,
    "unidade": "°C"
  },
  "umidade": {
    "valor": 45,
    "unidade": "%"
  },
  "vento": {
    "velocidade": 12.4,
    "unidadeVelocidade": "km/h",
    "direcaoGraus": 130,
    "direcaoCardeal": "Sudeste"
  },
  "condicao": {
    "codigo": 1,
    "descricao": "Predominantemente limpo"
  },
  "fonte": "Open-Meteo (https://open-meteo.com)"
}
```

---

## Tratamento de erros

Todo erro é interceptado pelo `GlobalExceptionHandler` e devolvido no mesmo formato, sem stacktrace vazando para o cliente.

| Situação | Status | `erro` |
|---|---|---|
| Serviço externo fora do ar, timeout ou sem conexão | `503` | `Servico de clima indisponivel` |
| Resposta recebida sem os dados meteorológicos esperados | `502` | `Dados meteorologicos indisponiveis` |
| Qualquer falha não prevista | `500` | `Erro interno` |

### Exemplo de resposta de erro

```json
{
  "status": 503,
  "erro": "Servico de clima indisponivel",
  "mensagem": "Nao foi possivel conectar ao servico de clima. Verifique a conexao e tente novamente.",
  "caminho": "/clima",
  "dataHora": "26/08/2026 14:07:32"
}
```

Para simular uma falha e ver o tratamento funcionando, basta apontar a URL base para um endereço inválido:

```properties
openmeteo.base-url=https://api.open-meteo.invalido/v1/forecast
```

---

## Configuração da API Key

A Open-Meteo não exige chave, mas o projeto já lê uma quando ela existir. Em `application.properties`:

```properties
openmeteo.api-key=${CLIMA_API_KEY:}
```

O valor vem da variável de ambiente `CLIMA_API_KEY`. Se ela não estiver definida, o campo fica vazio e o parâmetro simplesmente não é enviado. **A chave nunca é escrita no código-fonte nem versionada.**

Definindo a variável:

```bash
# Linux / macOS
export CLIMA_API_KEY=sua_chave_aqui

# Windows (PowerShell)
$env:CLIMA_API_KEY="sua_chave_aqui"
```

### Trocando por outra API

Como toda a comunicação externa está isolada em `OpenMeteoClient`, migrar para WeatherAPI, OpenWeather ou Tomorrow.io significa alterar essa classe e o DTO `OpenMeteoResponse`. O `Controller`, o `Service` e o contrato de saída (`ClimaResponse`) permanecem iguais — quem consome a API não percebe a mudança.

---

## Configurações disponíveis

| Propriedade | Padrão | Descrição |
|---|---|---|
| `openmeteo.base-url` | `https://api.open-meteo.com/v1/forecast` | Endpoint da API externa |
| `openmeteo.timeout-segundos` | `10` | Timeout de conexão e leitura |
| `openmeteo.api-key` | *(vazio)* | Chave de acesso, quando exigida |
| `clima.cidade.nome` | `Belo Horizonte` | Nome exibido na resposta |
| `clima.cidade.estado` | `MG` | Estado |
| `clima.cidade.latitude` | `-19.9167` | Latitude consultada |
| `clima.cidade.longitude` | `-43.9345` | Longitude consultada |
| `clima.cidade.fuso-horario` | `America/Sao_Paulo` | Fuso usado nas datas |

Trocar a cidade consultada exige apenas alterar as coordenadas — nenhuma linha de código muda.

---

## Estrutura do projeto

```
src/main/java/br/pucminas/clima/
├── ClimaApiApplication.java          # classe principal
├── client/
│   └── OpenMeteoClient.java          # única classe que conhece a API externa
├── config/
│   ├── CidadeProperties.java         # dados da cidade (application.properties)
│   ├── OpenMeteoProperties.java      # URL, timeout e API Key
│   └── RestClientConfig.java         # bean do RestClient com timeouts
├── controller/
│   └── ClimaController.java          # endpoints REST
├── dto/
│   ├── ClimaResponse.java            # contrato de saída da nossa API
│   ├── ErroResponse.java             # formato padrão de erro
│   └── OpenMeteoResponse.java        # mapeamento da resposta externa
├── exception/
│   ├── ApiExternaException.java
│   ├── DadosIndisponiveisException.java
│   └── GlobalExceptionHandler.java   # tratamento centralizado
├── service/
│   └── ClimaService.java             # regra de negócio e conversão
└── util/
    ├── CodigoTempoUtil.java          # códigos WMO → descrição em português
    └── DirecaoVentoUtil.java         # graus → ponto cardeal
```

### Fluxo de uma requisição

```
Cliente → ClimaController → ClimaService → OpenMeteoClient → API Open-Meteo
                                 ↓
                    valida, traduz e monta ClimaResponse
                                 ↓
                          JSON de resposta
```

---

## Testes

```bash
mvn test
```

Cobrem a conversão da resposta externa, o comportamento quando faltam dados e as classes utilitárias.

---

## Requisitos atendidos

- [x] Java + Spring Boot
- [x] API REST própria
- [x] Consumo de API externa de previsão do tempo
- [x] Dados de Belo Horizonte - MG
- [x] Processamento da resposta recebida (tradução de códigos WMO, conversão de direção do vento, normalização do JSON)
- [x] Endpoints `GET /clima` e `GET /clima/belo-horizonte`
- [x] API Key configurada via `application.properties` + variável de ambiente
- [x] Separação Controller / Service / Client / DTO / Config / Exception
- [x] Tratamento de falha de comunicação e de dados indisponíveis
- [x] Temperatura, umidade, vento (velocidade e direção), máxima/mínima, descrição, localização e data/hora
