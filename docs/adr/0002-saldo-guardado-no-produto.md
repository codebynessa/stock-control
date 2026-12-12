# ADR 0002: Saldo guardado no produto, com histórico de movimentações

- **Status:** Aceito
- **Data:** 12/12/2026

## Contexto

O sistema precisa informar o saldo de cada produto e impedir que ele fique negativo, inclusive quando duas saídas do mesmo produto acontecem ao mesmo tempo. Nenhum dos mecanismos de proteção funciona sozinho:

- A validação na aplicação dá uma mensagem clara ao usuário, mas lê o saldo antes de gravar e, por isso, não impede sozinha que duas operações simultâneas passem pela mesma checagem.
- O banco de dados é o único ponto compartilhado por todas as operações e instâncias da aplicação.
- Uma constraint `CHECK` do PostgreSQL só consegue olhar a própria linha. Ela não consegue verificar uma soma calculada sobre outras linhas.

Também já estava decidido que as movimentações são imutáveis e têm motivo obrigatório, e que uma correção é feita com uma nova movimentação (ver README).

## Decisão

O saldo fica **guardado em uma coluna da tabela de produto**, e cada movimentação continua registrada como histórico. As duas coisas mudam **na mesma transação**:

1. Atualização condicional do saldo, em um único comando no banco: o saldo só diminui se ainda houver quantidade suficiente (a condição `saldo >= quantidade` faz parte do `UPDATE`). O comando informa quantas linhas alterou. Se nenhuma foi alterada, a saída é recusada com a mensagem de estoque insuficiente.
2. Gravação da movimentação, somente se o passo anterior teve sucesso.

Proteções em camadas:

- **Aplicação:** valida os dados de entrada (quantidade maior que zero, produto existente e ativo) e traduz a recusa em uma mensagem clara.
- **Transação com atualização condicional:** o banco serializa as operações concorrentes sobre a mesma linha do produto.
- **Banco de dados:** constraint `CHECK (saldo >= 0)` como última barreira, caso algum caminho de código falhe.

O saldo **não é editável diretamente**: ele só muda por meio de movimentações. Todo produto nasce com saldo zero.

Consequência para as dependências definidas no ADR 0001: a consulta de produtos com estoque baixo passa a ler apenas a tabela de produtos. A Movimentação continua dependendo do Produto, porque atualiza o saldo dele.

## Alternativas consideradas

**1. Saldo calculado a partir das movimentações.** O saldo seria a soma de entradas menos saídas. Vantagem: uma única fonte da verdade, sem risco de divergência. Rejeitada porque a constraint contra saldo negativo deixa de existir (não há coluna para verificar), e a proteção contra concorrência dependeria de lembrar de bloquear uma linha em todo caminho de código. Um caminho esquecido reintroduz o bug, e o banco não o impediria. A leitura também fica mais cara conforme o histórico cresce.

**2. Bloqueio explícito da linha do produto antes de ler o saldo.** Funciona e é uma técnica válida, mas exige que todo código que altera o saldo siga o mesmo ritual. Rejeitada como mecanismo principal porque a atualização condicional alcança o mesmo resultado em um único comando.

**3. Controle otimista com versão da linha.** Quando dois concorrentes atualizam, um falha e precisa tentar de novo. Adequado quando conflitos são raros. Rejeitada porque produtos muito movimentados geram conflitos com frequência, o que significaria repetições constantes.

## Consequências

**Positivas**

- A proteção contra estoque negativo se apoia no banco, e vale também para quem acessar o banco sem passar pela aplicação.
- Leitura do saldo constante, sem somar o histórico.
- O código fica simples: um comando condicional e uma verificação do resultado.

**Negativas e riscos**

- **Divergência:** a coluna pode ficar diferente da soma das movimentações se algum caminho de código atualizar uma sem a outra. Mitigação: as duas escritas ficam na mesma transação, e uma consulta de conferência (saldo guardado contra soma do histórico) será mantida como teste automatizado.
- Há duas representações do mesmo fato (saldo e histórico), o que exige disciplina: nenhum código pode alterar o saldo fora do fluxo de movimentação.
- Produtos extremamente concorridos podem formar fila na atualização da mesma linha. Aceitável no volume esperado do MVP.

**Quando revisitar esta decisão**

- Surgir a necessidade de saldo por depósito, o que pediria uma tabela própria de saldos.
- A auditoria passar a exigir que o saldo seja sempre provado a partir do histórico, sem coluna guardada.
- O volume de movimentações de um mesmo produto causar contenção perceptível na atualização.
