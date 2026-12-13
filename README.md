# Stock Control

API REST de controle de estoque desenvolvida com Java e Spring Boot. Projeto de portfólio construído de forma incremental, simulando um sistema real de empresa: banco de dados versionado, regras de negócio testadas, concorrência tratada no banco e decisões de arquitetura documentadas.

> **Status:** MVP de back end concluído. Ainda não há interface web: a API é documentada e testável pelo Swagger UI.

## Problema que resolve

Pequenos negócios costumam controlar estoque em planilhas ou de memória. Isso gera três problemas: ninguém sabe a quantidade real, não existe histórico confiável do que entrou e saiu, e um erro de digitação pode deixar o saldo errado sem deixar rastro. Este sistema dá visibilidade confiável do saldo de cada produto e registra todas as movimentações, impedindo operações que deixem o estoque inconsistente.

## Funcionalidades

- Cadastro, consulta, edição e inativação de **categorias** e **produtos**
- Registro de **entradas e saídas** (movimentações de estoque), com motivo obrigatório
- Consulta do **saldo atual** por produto
- **Histórico** de movimentações por produto, com filtro por tipo e período
- Lista de produtos com **estoque baixo** (saldo menor ou igual ao mínimo)
- **Busca** de produtos por nome, SKU e categoria, com paginação
- Respostas de erro padronizadas (RFC 9457, `application/problem+json`)
- Documentação interativa (Swagger UI)

## Regras de negócio

| Regra | Onde é garantida |
|---|---|
| Uma saída não pode ser maior que o saldo | Atualização condicional no banco, dentro de transação; constraint `CHECK (balance >= 0)` como última barreira |
| A quantidade de uma movimentação deve ser maior que zero | Bean Validation, Service e constraint `CHECK` |
| O motivo da movimentação é obrigatório | Bean Validation, Service e constraint `CHECK` |
| O SKU de um produto é único | Constraint `UNIQUE` (violação devolve 409) |
| Produto inativo não recebe movimentações | Service |
| Movimentações não são alteradas (correção é uma nova movimentação) | A API não expõe edição nem exclusão |
| O saldo só muda por movimentação | A API não expõe edição do saldo |

## Tecnologias

- Java 25 e Spring Boot 4.2 (Spring Web MVC)
- Spring Data JPA (Hibernate) e PostgreSQL 18
- Flyway (migrações versionadas)
- Bean Validation
- springdoc-openapi (Swagger UI)
- JUnit 5, Mockito e Testcontainers
- Maven e Docker Compose

## Arquitetura

Camadas (Controller, Service, Repository) organizadas **por funcionalidade**: `category`, `product` e `movement`.

- **Controller:** HTTP e DTOs. Sem regra de negócio.
- **Service:** regras de negócio e transações. Sem tipos de HTTP.
- **Repository:** acesso ao banco.

Dependências entre funcionalidades, sem ciclo: `product → category` e `movement → product`.

### Decisões de arquitetura (ADRs)

- [ADR 0001: arquitetura em camadas por funcionalidade](docs/adr/0001-camadas-por-funcionalidade.md)
- [ADR 0002: saldo guardado no produto, com histórico de movimentações](docs/adr/0002-saldo-guardado-no-produto.md)

### Como o estoque nunca fica negativo

A saída é uma única instrução no banco: `UPDATE ... SET balance = balance - :quantidade WHERE id = :id AND balance >= :quantidade`. O banco trava a linha, e o segundo de dois pedidos simultâneos reavalia a condição depois do primeiro. Se nenhuma linha for alterada, a saída é recusada (409) e nenhuma movimentação é gravada. A atualização do saldo e o registro da movimentação acontecem na mesma transação. Um teste de integração com PostgreSQL real (Testcontainers) dispara duas saídas simultâneas do saldo inteiro e verifica que apenas uma passa.

## Como executar

**Requisitos:** JDK 25 e Docker.

```bash
# 1. Clone o repositório
git clone https://github.com/codebynessa/stock-control.git
cd stock-control

# 2. Crie o arquivo de variáveis de ambiente e defina a senha do banco
cp .env.example .env        # PowerShell: Copy-Item .env.example .env

# 3. Suba o PostgreSQL
docker compose up -d

# 4. Execute a aplicação
./mvnw spring-boot:run      # PowerShell: .\mvnw spring-boot:run
```

- A API sobe em `http://localhost:8080` e a documentação em **http://localhost:8080/swagger-ui.html**.
- O PostgreSQL do Docker é publicado na porta **5433** (e não na 5432) para não conflitar com um PostgreSQL instalado localmente. A porta aparece em `compose.yaml` e em `application.properties`.
- As tabelas são criadas automaticamente pelo Flyway na primeira execução.
- O `mvnw` usa o Java definido em `JAVA_HOME`; ele deve apontar para o JDK 25.

### Variáveis de ambiente (`.env`)

| Variável | Descrição |
|---|---|
| `DB_NAME` | Nome do banco |
| `DB_USER` | Usuário do banco |
| `DB_PASSWORD` | Senha do banco (nunca vai para o Git) |

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| POST | `/api/categories` | Cria categoria |
| GET | `/api/categories` | Lista categorias |
| GET / PUT | `/api/categories/{id}` | Consulta / renomeia |
| PATCH | `/api/categories/{id}/deactivate` | Inativa |
| POST | `/api/products` | Cria produto |
| GET | `/api/products?q=&categoryId=&page=&size=` | Busca com paginação |
| GET | `/api/products/low-stock` | Produtos com estoque baixo |
| GET / PUT | `/api/products/{id}` | Consulta / edita |
| PATCH | `/api/products/{id}/deactivate` | Inativa |
| POST | `/api/movements` | Registra entrada ou saída |
| GET | `/api/products/{id}/movements?type=&from=&to=` | Histórico do produto |

**Códigos de resposta:** 201 criado, 204 sem conteúdo, 400 validação, 404 não encontrado, 409 conflito (estoque insuficiente, produto inativo, SKU duplicado).

### Exemplo de uso

```bash
# Categoria e produto
curl -X POST localhost:8080/api/categories -H "Content-Type: application/json" \
  -d '{"name": "Bebidas"}'
curl -X POST localhost:8080/api/products -H "Content-Type: application/json" \
  -d '{"sku": "AGUA-500", "name": "Água 500ml", "categoryId": 1, "minimumStock": 5}'

# Entrada de 10 unidades
curl -X POST localhost:8080/api/movements -H "Content-Type: application/json" \
  -d '{"productId": 1, "type": "ENTRY", "quantity": 10, "reason": "compra inicial"}'

# Saída maior que o saldo: 409 Conflict
curl -X POST localhost:8080/api/movements -H "Content-Type: application/json" \
  -d '{"productId": 1, "type": "EXIT", "quantity": 15, "reason": "teste"}'
```

## Testes

```bash
./mvnw test      # PowerShell: .\mvnw test
```

O Docker precisa estar em execução, porque os testes de integração sobem um PostgreSQL próprio com Testcontainers (não usam o banco de desenvolvimento).

- **Unitários (Mockito):** regras do `StockMovementService` (quantidade inválida, motivo em branco, produto inexistente ou inativo, saldo insuficiente, nada gravado quando a saída falha).
- **Controller (`@WebMvcTest`):** validação de entrada e mapeamento de erros para status HTTP.
- **Integração com PostgreSQL real:** inicialização do contexto, validação do schema pelo Hibernate e concorrência: duas saídas simultâneas do saldo inteiro, apenas uma é aceita.

## Estrutura do projeto

```
src/main/java/io/github/codebynessa/stock_control/
├── category/    entidade, repository, service, controller e DTOs
├── product/
├── movement/
└── common/      tratamento de erros e paginação
src/main/resources/db/migration/   migrações do Flyway
docs/adr/                          decisões de arquitetura
compose.yaml                       PostgreSQL para desenvolvimento
```

## Melhorias futuras

- Autenticação e usuários, registrando quem fez cada movimentação
- Fornecedores e pedidos de compra
- Teste de consistência (saldo guardado contra a soma do histórico)
- Testes de integração das consultas de busca e de histórico
- Integração contínua (GitHub Actions) e Dockerfile da aplicação
- Interface web consumindo a API

## Licença

A definir.