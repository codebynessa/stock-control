# Stock Control

API REST de controle de estoque desenvolvida com Java e Spring Boot. Projeto de portfólio construído de forma incremental, simulando um sistema real de empresa.

> **Status:** em desenvolvimento inicial. Hoje existe apenas o esqueleto da aplicação. Tudo que aparece como *planejado* ainda não foi implementado.

## Problema que resolve
 Pequenos negócios costumam controlar estoque em planilhas ou de memória. Isso gera três problemas: ninguém sabe a quantidade real, não existe histórico confiável do que entrou e saiu, e um erro de digitação pode deixar o saldo errado sem deixar rastro. Este sistema busca dar visibilidade confiável do saldo de cada produto e registrar todas as movimentações, impedindo operações que deixem o estoque inconsistente.


## Escopo do MVP (planejado)

- Cadastro de categorias e produtos
- Registro de entradas e saídas (movimentações de estoque)
- Consulta do saldo atual por produto
- Histórico de movimentações por produto
- Lista de produtos com estoque no mínimo ou abaixo dele
- Busca e filtros com paginação

**Fora do MVP:** fornecedores, autenticação e usuários, preço e custo, múltiplos depósitos, lote e validade, interface web.

## Regras de negócio principais (planejadas)

- Uma saída não pode ser maior que o saldo disponível
- A quantidade de uma movimentação deve ser maior que zero
- O SKU de um produto é único
- Movimentações não são alteradas: uma correção é uma nova movimentação, com motivo obrigatório
- Produto inativo não recebe movimentações

## Tecnologias

**Em uso hoje:** Java 25, Spring Boot 4.2.0, Maven.

**Planejadas (ainda não adicionadas):** PostgreSQL, Spring Data JPA, JUnit e Mockito, Docker.

## Como executar

**Requisitos:** JDK 25 (a variável `JAVA_HOME` deve apontar para ele).

```bash
# Linux / macOS / Git Bash
./mvnw spring-boot:run

# Windows (PowerShell)
.\mvnw spring-boot:run
```

A aplicação sobe na porta 8080. Por enquanto ela não possui nenhum endpoint, então acessar `http://localhost:8080` retorna um erro 404, que é o comportamento esperado.

Para rodar os testes:

```bash
./mvnw test
```

## Decisões de arquitetura

Camadas por funcionalidade (Controller, Service, Repository). As decisões importantes serão registradas como ADRs em `docs/adr`.

## Licença

A definir.