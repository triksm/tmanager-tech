# T-Manager Tech

## Status do projeto

Em desenvolvimento.

## Tecnologias aplicadas

- Java 17
- Java Swing
- JDBC
- MySQL
- Maven
- NetBeans
- Git e GitHub

## Time de desenvolvedores

- Tárik Silva Maurício

## Objetivo do software

O T-Manager Tech é uma aplicação desktop para organizar atendimentos de
assistências técnicas de computadores. O sistema centraliza clientes,
equipamentos, técnicos e ordens de serviço, permitindo acompanhar o reparo
desde a entrada do equipamento até a finalização.

## Funcionalidades do sistema

- cadastrar e consultar clientes;
- cadastrar equipamentos vinculados aos clientes;
- consultar os técnicos responsáveis;
- abrir ordens de serviço;
- registrar o problema relatado pelo cliente;
- atualizar o status da manutenção;
- acompanhar ordens abertas, em análise, em manutenção e finalizadas;
- apresentar indicadores no painel operacional;
- armazenar os dados em banco MySQL.

## Configuração do banco de dados

1. Execute `banco/tmanager_tech.sql` no MySQL Workbench.
2. Configure as variáveis de ambiente quando os valores padrão não forem adequados:
   - `TMANAGER_DB_URL`;
   - `TMANAGER_DB_USER`;
   - `TMANAGER_DB_PASSWORD`.
3. Abra o projeto no NetBeans e execute `br.com.tmanagertech.Main`.

O endereço padrão é `jdbc:mysql://localhost:3306/tmanager_tech`, com usuário
`root` e senha vazia. Senhas reais não devem ser incluídas no repositório.

## Estrutura

- `src/main/java`: código-fonte Java.
- `banco`: script de criação e povoamento do MySQL.
- `pom.xml`: configuração Maven e dependência do conector MySQL.

