# NFe-processor

API que recebe lotes de notas fiscais eletrônicas (NF-e) em XML e processa cada nota em segundo plano com RabbitMQ: extrai os dados, valida as regras fiscais, consulta a situação da nota num serviço externo e guarda o resultado. Quem enviou acompanha o status de cada nota pela API.

> 🚧 Projeto em construção. Veja o [andamento](#andamento).

## Stack

Java 21 · Spring Boot · Spring Data JPA · PostgreSQL · Flyway · Spring AMQP · RabbitMQ · Docker Compose

## Como rodar

**Pré-requisitos:** Java 21 e Docker.

```bash
# 1. Variáveis de ambiente
cp .env.example .env

# 2. Postgres e RabbitMQ
docker compose up -d

# 3. Aplicação
./mvnw spring-boot:run
```

No Windows, use `mvnw.cmd spring-boot:run`.

A API sobe em `http://localhost:8080`. O painel do RabbitMQ fica em `http://localhost:15672` (usuário `guest`, senha `guest`).

Para conferir se a aplicação está conectada ao banco e ao RabbitMQ:

```bash
curl http://localhost:8080/actuator/health
```

## Como usar

### Enviar um lote

Envie um ou mais XMLs no campo `arquivos` (multipart). Há exemplos em [`src/test/resources/nfe/`](src/test/resources/nfe/).

```bash
curl -i \
  -F "arquivos=@src/test/resources/nfe/valida-1-item.xml" \
  -F "arquivos=@src/test/resources/nfe/valida-3-itens.xml" \
  -F "arquivos=@src/test/resources/nfe/malformado.xml" \
  http://localhost:8080/lotes
```

A resposta é `202 Accepted`: o lote foi recebido e será processado em segundo plano. O header `Location` aponta para a consulta do lote.

```
HTTP/1.1 202
Location: http://localhost:8080/lotes/1

{"id":1}
```

No PowerShell, use `curl.exe` no lugar de `curl`.

**Regras do upload:**

- De 1 a 100 arquivos por lote.
- Apenas arquivos `.xml` e não vazios.
- Até 1 MB por arquivo e 5 MB por requisição.
- Se um arquivo for inválido, o lote inteiro é recusado com `400` e nada é gravado.

O conteúdo do XML não é lido no upload. Um XML malformado é aceito e termina com status `ERRO` durante o processamento.

### Consultar um lote

```bash
curl http://localhost:8080/lotes/1
```

```json
{
  "id": 1,
  "criadoEm": "2026-12-16T03:00:00Z",
  "status": "EM_PROCESSAMENTO",
  "notas": [
    { "id": 1, "nomeArquivo": "valida-1-item.xml", "status": "RECEBIDA", "motivoErro": null },
    { "id": 2, "nomeArquivo": "valida-3-itens.xml", "status": "RECEBIDA", "motivoErro": null },
    { "id": 3, "nomeArquivo": "malformado.xml", "status": "RECEBIDA", "motivoErro": null }
  ]
}
```

Um lote inexistente retorna `404`.

## Status

### Da nota

| Status | Significado |
|---|---|
| `RECEBIDA` | Salva no upload, aguardando processamento |
| `PROCESSANDO` | Em processamento |
| `PROCESSADA` | Processada e autorizada |
| `CANCELADA` | Processada; a nota está cancelada no serviço externo |
| `DUPLICADA` | A chave de acesso já tinha sido processada |
| `ERRO` | XML inválido ou regra fiscal violada (motivo em `motivoErro`) |

### Do lote

O status do lote não é guardado no banco. Ele é calculado na consulta, a partir das notas:

| Situação das notas | Status do lote |
|---|---|
| Alguma `RECEBIDA` ou `PROCESSANDO` | `EM_PROCESSAMENTO` |
| Todas finalizadas, nenhuma `ERRO` ou `DUPLICADA` | `CONCLUIDO` |
| Todas finalizadas, alguma `ERRO` ou `DUPLICADA` | `CONCLUIDO_COM_ERROS` |

`CANCELADA` conta como sucesso: a nota foi processada corretamente, e o resultado é que ela está cancelada.

## Andamento

- [x] Infraestrutura local com Postgres e RabbitMQ
- [x] Modelagem com Flyway (lote, nota, item da nota)
- [x] Upload de lote com resposta `202`
- [x] Consulta de lote com status calculado
- [ ] Publicação de uma mensagem por nota após o commit
- [ ] Consumer e parser do XML
- [ ] Validações fiscais (CNPJ, soma dos itens, chave duplicada)
- [ ] Consulta da situação da nota em serviço externo simulado (WireMock)
- [ ] Retry com backoff e dead-letter queue
- [ ] Consumer idempotente
- [ ] Testes de integração com Testcontainers e CI no GitHub Actions

## Dados de exemplo

Os XMLs de `src/test/resources/nfe/` são fictícios, montados no layout oficial da NF-e. Nenhuma nota real é versionada neste repositório.