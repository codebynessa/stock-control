# ADR 0001: Arquitetura em camadas organizada por funcionalidade

- **Status:** Aceito
- **Data:** 12/12/2026

## Contexto

O Stock Control é uma API de controle de estoque com um MVP pequeno: três funcionalidades (Categoria, Produto e Movimentação) e oito requisitos funcionais. As forças que pesam nesta decisão:

- O projeto é desenvolvido por uma única pessoa, que também precisa conseguir explicar cada decisão.
- O sistema é pequeno, então estrutura demais custa mais do que entrega.
- As regras de negócio (por exemplo, "uma saída não pode ser maior que o saldo") precisam ser testáveis sem subir HTTP nem banco de dados.
- O saldo é calculado a partir das movimentações, então Produto e Movimentação tendem a depender um do outro, e isso precisa ser controlado desde o início.

Esta decisão trata da organização do código. A garantia de consistência do saldo sob concorrência acontece na fronteira com o banco (transação e controle de concorrência) e será tratada em outro ADR.

## Decisão

Adotar uma arquitetura em camadas **organizada por funcionalidade**: cada funcionalidade tem o seu pacote, e dentro dele as camadas Controller, Service e Repository.

Responsabilidades:

- **Controller:** recebe e responde HTTP. Não contém regra de negócio.
- **Service:** concentra as regras de negócio e define os limites das transações. Não conhece tipos de HTTP.
- **Repository:** acesso ao banco de dados. Não contém regra de negócio.

Direção das dependências:

- Dentro de uma funcionalidade: Controller → Service → Repository. Nenhuma camada chama a de cima.
- Entre funcionalidades: `Produto → Categoria` e `Movimentação → Produto`. O Produto **não conhece** a Movimentação.
- O cálculo do saldo e a consulta de produtos com estoque baixo ficam do lado da Movimentação, que já depende do Produto. Isso evita uma dependência circular.

As entidades JPA são usadas diretamente pelas regras, sem uma camada de domínio separada.

## Alternativas consideradas

**1. Domínio separado da persistência.** Classes de domínio sem anotações de framework, mais entidades JPA e conversão entre elas. Ganho: regras testáveis sem Spring nem JPA. Custo concreto: duas representações para cada uma das três entidades, código de conversão e mais testes. Rejeitada porque o Service já é testável com Mockito sem subir nada, então o ganho não compensa neste tamanho.

**2. Clean/Hexagonal completa.** Casos de uso, portas e adaptadores. Custo concreto: uma classe por caso de uso (cerca de oito requisitos), uma interface de porta para cada acesso externo e mapeamentos entre todas as camadas. Rejeitada porque o código extra não resolve nenhum problema que o MVP tenha.

**3. Organização por camada** (pacotes `controller`, `service`, `repository` globais). É a mais simples de começar, mas espalha cada funcionalidade por vários pacotes e esconde as dependências entre elas. Rejeitada porque organizar por funcionalidade deixa visível quem depende de quem, o que ajuda a evitar o ciclo entre Produto e Movimentação.

## Consequências

**Positivas**

- Poucas classes e fácil de entender, adequado ao tamanho do MVP.
- Regras de negócio concentradas no Service, testáveis com testes de unidade e Mockito.
- As dependências entre funcionalidades são explícitas e sem ciclo.

**Negativas e riscos**

- O Service fica acoplado às entidades JPA. Trocar a tecnologia de persistência exigiria refatoração.
- A arquitetura depende de disciplina: regra de negócio só no Service, nenhum tipo de HTTP no Service, nenhuma regra no Repository nem no Controller. Se essa disciplina falhar, as camadas viram código misturado.
- Qualquer nova dependência entre funcionalidades precisa ser avaliada para não recriar um ciclo.

**Quando revisitar esta decisão**

- As regras ficarem tão numerosas ou complexas que o Service se torne longo e difícil de testar.
- Surgir uma segunda forma de entrada além da API HTTP (por exemplo, importação em lote ou mensageria) que precise reutilizar as mesmas regras.
- Houver necessidade real de trocar o banco ou a tecnologia de persistência.
- Mudanças nas entidades feitas apenas para atender o banco começarem a conflitar com as regras de negócio.