# Sistema de Locadora de Veículos

Projeto acadêmico de Banco de Dados desenvolvido em equipe, integrando Java e PostgreSQL por meio de JDBC. A aplicação de console demonstra operações de cadastro, consultas relacionais e regras de negócio implementadas diretamente no banco de dados.

## Tecnologias

- Java (JDK 25, configuração original do Eclipse)
- PostgreSQL e PL/pgSQL
- JDBC (driver PostgreSQL)
- Eclipse IDE e brModelo

## Funcionalidades

- CRUD de clientes: cadastro, listagem, atualização e exclusão.
- Consultas de locações, histórico de clientes, acessórios e pagamentos.
- INNER JOIN, LEFT JOIN, GROUP BY, HAVING e ORDER BY.
- Relacionamento N:N entre locações e acessórios.
- View `vw_relatorio_locacoes`: centraliza informações de locações.
- Function `calcular_valor_locacao`: calcula diárias, tarifa multidiária, multas por atraso e acessórios.
- Procedure `registrar_devolucao`: valida a devolução, registra a data e recalcula o valor usando a function.
- Simulação de devolução em Java com transação e rollback, preservando os dados originais.

## Modelagem de dados

O banco possui sete tabelas: `cliente`, `categoria`, `veiculo`, `acessorio`, `locacao`, `pagamento` e `locacao_acessorio` (associativa). Os modelos conceitual e lógico estão disponíveis na pasta `brModelo`.

## Estrutura do repositório

```text
brModelo/       Modelos conceitual e lógico
Java/           Projeto Eclipse e código-fonte
  src/
    cliente/    Modelo, DAO e menu CRUD
    conectaBD/  Conexão JDBC e teste de conexão
    consultas/  Central de consultas e simulação de devolução
  lib/          Instruções para obter o driver JDBC
SQL/            Script de criação, dados de exemplo e consultas
```

## Como executar

1. Instale o PostgreSQL, o JDK 25 e o Eclipse.
2. Crie um banco vazio chamado `locacao` e execute `SQL/SQL_locacao.sql` nele uma única vez. O script inclui dados e operações demonstrativas; utilize um banco de testes.
3. Baixe o [driver JDBC do PostgreSQL](https://jdbc.postgresql.org/download/) e salve-o como `Java/lib/postgresql.jar`.
4. No Eclipse, importe a pasta `Java` por **File > Import > General > Existing Projects into Workspace**.
5. Em **Run Configurations > Environment**, configure `DB_PASSWORD` com sua senha local para cada classe que executar. Opcionalmente configure `DB_USER` (padrão `postgres`) e `DB_URL` (padrão `jdbc:postgresql://localhost:5432/locacao`). Não publique credenciais.
6. Execute `testeConexaoBD.java` para testar a conexão, `MenuCliente.java` para acessar o CRUD ou `ConsultasLocadora.java` para acessar as consultas e a simulação.

## Objetivo acadêmico

Demonstrar a integração entre aplicação e banco relacional, a organização do acesso a dados com DAO e a centralização de regras de negócio em SQL. Não se trata de um sistema comercial completo: o cadastro de pagamentos está no script SQL e a aplicação Java oferece sua consulta.

Os registros de clientes no script público foram substituídos por exemplos genéricos.
