# Processamento de Matrículas com Spring Boot, REST e RabbitMQ

**Repositório:** https://github.com/GustavoK101/Mensageria-Java

**Alunos:**

| Nome | RA |
|------|----|
| Gustavo Kramer | 2554666 |
| Juan Gabriel Benitez Bogo | 02601753 |

**Disciplina:** Integração de Software — UTFPR
**Trabalho Prático 3:** Spring Boot, REST e RabbitMQ

## Descrição

A API recebe solicitações de matrícula por REST e as processa de forma **assíncrona** com RabbitMQ (CloudAMQP).
Depois do processamento, o sistema informa se a matrícula foi aprovada (`SUCESSO`) ou rejeitada (`FALHA`).

## Fluxo

```
POST /matriculas ──► Exchange matricula.direct ──(2554666.solicitadas)──► Fila aluno.2554666.matriculas.solicitadas
                                                                                   │
                                                                                   ▼
                                                          SolicitacaoConsumer (@RabbitListener) valida os dados
                                                                                   │
                                                                                   ▼
Console ◄── ResultadoConsumer ◄── Fila aluno.2554666.matriculas.resultado ◄──(2554666.resultado)── Exchange matricula.direct
```

| Exchange           | Fila                                     | Routing key            |
|--------------------|------------------------------------------|------------------------|
| `matricula.direct` | `aluno.2554666.matriculas.solicitadas`   | `2554666.solicitadas`  |
| `matricula.direct` | `aluno.2554666.matriculas.resultado`     | `2554666.resultado`    |

As mensagens trafegam em **JSON**, com o conversor `JacksonJsonMessageConverter`.

## Estrutura

```
src/main/java/br/edu/utfpr/matriculas
├── MatriculasApplication.java        # Classe principal
├── config/
│   ├── RabbitProperties.java         # Exchange, filas e routing keys (lidos do application.yml)
│   ├── RabbitConfig.java             # Conversor JSON das mensagens
│   └── RabbitLocalConfig.java        # Declara exchange/filas só no profile "local" (RabbitMQ local)
├── controller/
│   └── MatriculaController.java      # POST /matriculas -> publica no RabbitMQ
├── dto/
│   ├── SolicitacaoMatricula.java     # ra, nome, curso
│   ├── ResultadoMatricula.java       # ra, nome, curso, status
│   └── StatusMatricula.java          # SUCESSO | FALHA
└── service/
    ├── MatriculaProducer.java        # Publica a solicitação na exchange
    ├── SolicitacaoConsumer.java      # Consome solicitações, valida e publica o resultado
    └── ResultadoConsumer.java        # Consome resultados e exibe no console
src/main/resources/application.yml    # Conexão CloudAMQP + nomes das filas
```

## Regra de validação

A solicitação só é **válida** quando `ra`, `nome` e `curso` estão preenchidos (não nulos e não vazios).
Nesse caso o status é `SUCESSO`; se algum faltar, o status é `FALHA`.

## Como executar

Pré-requisito: **JDK 17 ou superior**.

1. Host, usuário e virtual host do CloudAMQP já estão no `application.yml`. A senha **não** fica no
   repositório: informe-a pela variável de ambiente `RABBITMQ_PASSWORD` (dados no Moodle).
   Os demais valores também podem ser sobrescritos por variável de ambiente
   (`RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USERNAME`, `RABBITMQ_VHOST`).

2. Suba a aplicação:

   ```bash
   RABBITMQ_PASSWORD=<senha> ./mvnw spring-boot:run
   # Windows (PowerShell): $env:RABBITMQ_PASSWORD="<senha>"; .\mvnw.cmd spring-boot:run
   ```

3. Envie uma solicitação (ou use o [`requests.http`](requests.http)):

   ```bash
   curl -X POST http://localhost:8080/matriculas \
        -H "Content-Type: application/json" \
        -d '{"ra":"123456","nome":"João da Silva","curso":"Engenharia de Software"}'
   ```

   Resposta `202 Accepted`: a solicitação foi aceita e será processada de forma assíncrona.

4. No console da aplicação aparece:

   ```
   Matrícula do aluno João da Silva (RA: 123456) processada com status SUCESSO.
   ```

### Teste com RabbitMQ local (opcional)

Sem acesso ao CloudAMQP, dá para testar com um RabbitMQ em Docker. O profile `local` cria a exchange e as filas,
que no CloudAMQP já existem:

```bash
docker run -d --rm --name rabbit -p 5672:5672 rabbitmq:4-alpine
RABBITMQ_HOST=localhost RABBITMQ_USERNAME=guest RABBITMQ_PASSWORD=guest RABBITMQ_VHOST=/ \
  ./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

### Testes automatizados

```bash
./mvnw test
```

## Evidências de execução

Capturas do fluxo completo usando a instância CloudAMQP, na pasta [`evidencias/`](evidencias):

| Arquivo | Conteúdo |
|---------|----------|
| `01-requisicoes-post.png` | Três `POST /matriculas` (válida, nome vazio, sem curso), todos com resposta `202` |
| `02-console-aplicacao.png` | Console da aplicação: publicação, consumo, validação e as mensagens finais (SUCESSO / FALHA / FALHA) |
| `03-filas-cloudamqp.png` | Painel do CloudAMQP (LavinMQ) com as filas do RA 2554666, cada uma com 1 consumidor |
| `04-fila-solicitacoes.png` | Detalhes da fila `aluno.2554666.matriculas.solicitadas` (gráfico de mensagens publicadas) |
| `05-fila-resultado.png` | Detalhes da fila `aluno.2554666.matriculas.resultado` |

## Exemplo de execução

```
INFO  MatriculaProducer   : Solicitação publicada [exchange=matricula.direct, routingKey=2554666.solicitadas]: SolicitacaoMatricula[ra=123456, nome=João da Silva, curso=Engenharia de Software]
INFO  SolicitacaoConsumer : Solicitação recebida: SolicitacaoMatricula[ra=123456, nome=João da Silva, curso=Engenharia de Software]
INFO  SolicitacaoConsumer : Resultado publicado [exchange=matricula.direct, routingKey=2554666.resultado]: ResultadoMatricula[ra=123456, nome=João da Silva, curso=Engenharia de Software, status=SUCESSO]
Matrícula do aluno João da Silva (RA: 123456) processada com status SUCESSO.
INFO  SolicitacaoConsumer : Resultado publicado [...]: ResultadoMatricula[ra=654321, nome=, curso=Engenharia de Software, status=FALHA]
Matrícula do aluno  (RA: 654321) processada com status FALHA.
```
