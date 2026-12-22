# PayFlowAPI

[![CI](https://github.com/Joelson0935/PayFlowAPI/actions/workflows/ci.yml/badge.svg?branch=develop)](https://github.com/Joelson0935/PayFlowAPI/actions/workflows/ci.yml)

API de pagamentos orientada a eventos, feita com Java 21, Spring Boot e Apache Kafka.

Ela registra um pagamento e avisa o resto do sistema que ele aconteceu, com três garantias:

- **Nenhum pagamento duplicado**, mesmo com requisições repetidas ou simultâneas.
- **Nenhum evento perdido**, mesmo com o Kafka fora do ar.
- **Eventos em ordem** para cada conta.

Faz parte do **PayFlow**, um projeto com dois microsserviços que conversam só por eventos. O segundo, a [CashBackAPI](https://github.com/Joelson0935/CashBackAPI), consome estes eventos e credita 2% de cashback na carteira da conta.

## Arquitetura

```mermaid
flowchart LR
    cliente([Cliente]) -->|POST /pagamentos| api[API]
    api -->|uma única transação| banco[(PostgreSQL<br/>pagamento + evento_outbox)]
    relay[OutboxRelay<br/>a cada 1 segundo] -->|busca pendentes| banco
    relay -->|publica| kafka[[Kafka<br/>pagamento-realizado]]
    kafka --> cashback[CashBackAPI<br/>credita o cashback]
```

## Como rodar

Você só precisa do **Docker**. Este comando sobe o sistema inteiro, com as duas APIs, os bancos, o Kafka e o Kafka UI, usando as imagens publicadas no GitHub Container Registry:

```bash
docker compose --profile completo up -d
```

| O que abrir | Endereço |
|---|---|
| Swagger da PayFlowAPI | http://localhost:8080/swagger-ui.html |
| Swagger da CashBackAPI | http://localhost:8081/swagger-ui.html |
| Kafka UI | http://localhost:8090 |

Para parar tudo:

```bash
docker compose --profile completo down
```

### Para desenvolver

Sem o perfil, o compose sobe só o PostgreSQL, o Kafka e o Kafka UI, e a API roda pela IDE ou pelo Maven. Aqui você precisa também do **Java 21**.

```bash
docker compose up -d
./mvnw spring-boot:run
```

No Windows, use `.\mvnw.cmd spring-boot:run`.

## Como usar

```bash
curl -i -X POST http://localhost:8080/pagamentos \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: 5f0c1c52-1111-4a7e-9f53-0d2f6a1c8e22" \
  -d '{"contaId": "7b1e5a52-6c1b-4a7e-9f53-0d2f6a1c8e11", "valor": 10.50}'
```

```json
{
  "id": "2191b336-3d47-40f8-8ccb-b362249e3889",
  "contaId": "7b1e5a52-6c1b-4a7e-9f53-0d2f6a1c8e11",
  "valor": 10.50,
  "criadoEm": "2026-12-20T13:45:12.600921Z"
}
```

| Situação | Resposta |
|---|---|
| Chave nova | `201`, cria o pagamento |
| Mesma chave e mesmos dados | `200`, devolve o pagamento original |
| Mesma chave com dados diferentes | `422` |
| Dados inválidos ou sem `Idempotency-Key` | `400` |

## Decisões técnicas

### Outbox: por que não publicar direto no Kafka?

Banco e Kafka não compartilham a mesma transação. Publicando direto, uma queda entre os dois passos deixaria um pagamento sem evento, ou um evento sem pagamento.

Por isso o evento é gravado na tabela `evento_outbox`, **na mesma transação** do pagamento: ou os dois são salvos, ou nenhum é. Depois, o `OutboxRelay` publica os pendentes e só os marca como publicados quando o Kafka confirma.

```mermaid
sequenceDiagram
    participant R as OutboxRelay
    participant B as PostgreSQL
    participant K as Kafka
    loop a cada 1 segundo
        R->>B: busca pendentes com FOR UPDATE
        R->>K: envia o evento
        alt Kafka confirma
            K-->>R: ack
            R->>B: marca como publicado
        else falha ou demora
            R->>R: para e tenta no próximo ciclo
        end
    end
```

### Idempotência: e se o cliente repetir a requisição?

Buscar a chave antes de inserir não basta: duas requisições simultâneas podem não encontrar nada e inserir as duas. Quem decide é o banco, com uma restrição única e `INSERT ... ON CONFLICT DO NOTHING`.

### Duas instâncias da API no ar

A busca dos pendentes usa `SELECT ... FOR UPDATE`, para que duas instâncias não publiquem o mesmo evento ao mesmo tempo.

### Ordem dos eventos

A chave da mensagem é o `contaId`. O Kafka mantém em ordem as mensagens com a mesma chave, e o relay para na primeira falha em vez de pular para o próximo evento.

## Evento publicado

Tópico `pagamento-realizado`, com 3 partições e o `contaId` como chave:

```json
{
  "eventId": "12c7af40-70c8-4f5a-9f12-acc82506f3b5",
  "pagamentoId": "b5f0f805-5de9-4e25-b51a-17b016b4b034",
  "contaId": "7b1e5a52-6c1b-4a7e-9f53-0d2f6a1c8e11",
  "valor": 10.50,
  "ocorridoEm": "2026-12-20T15:30:06.843096Z"
}
```

> **Para quem consome:** a entrega é "pelo menos uma vez", então o mesmo evento pode chegar repetido. Use o `eventId` para ignorar repetições.

## Testes

```bash
./mvnw verify
```

Os testes usam PostgreSQL e Kafka reais, com Testcontainers. Basta o Docker estar no ar. Entre outros cenários, eles provam que:

- 10 requisições simultâneas com a mesma chave geram 1 pagamento e 1 evento;
- se a outbox falhar, o pagamento também não é salvo;
- se o envio falhar, o relay retoma do ponto em que parou, na ordem;
- dois relays ao mesmo tempo não duplicam eventos.

## Limitações conhecidas

- Um evento que o Kafka sempre recuse bloqueia os seguintes.
- Não há autenticação, deixada de fora desta primeira versão.

## Tecnologias

Java 21 · Spring Boot 4 · Spring Data JPA · Spring Kafka · PostgreSQL 17 · Flyway · Apache Kafka 4 · Docker · Docker Compose · Testcontainers · JUnit 6 · GitHub Actions · GitHub Container Registry
