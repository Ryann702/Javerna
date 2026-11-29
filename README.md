# Javerna

## Etapa 2 — API REST

Use Java 17, Maven e um PostgreSQL local. Crie um banco vazio chamado
`javerna` e conceda ao usuário da aplicação permissão para criar tabelas
no esquema. Na raiz do projeto, configure no PowerShell:

```powershell
$env:JAVERNA_DB_URL = 'jdbc:postgresql://localhost:5432/javerna'
$env:JAVERNA_DB_USER = 'postgres'
$env:JAVERNA_DB_PASSWORD = Read-Host 'Senha do PostgreSQL'
$env:JAVERNA_SENHA_ADMIN = Read-Host 'Defina a senha do administrador'
$env:JAVERNA_SENHA_CONSULTA = Read-Host 'Defina a senha do leitor'
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
```

O perfil `demo` cria ou atualiza as tabelas, carrega os dados fictícios da
primeira etapa e mostra o SQL no terminal. Use um banco dedicado à apresentação.
Sem esse perfil, a aplicação espera um esquema já preparado.

### Demonstração no Postman

Importe [a coleção](doc/Javerna.postman_collection.json). Preencha as variáveis
`senhaAdmin` e `senhaConsulta` com as senhas escolhidas acima. A URL padrão
é `http://localhost:8080`. Execute os pedidos na ordem da coleção. Os logins
gravam os tokens e os cadastros gravam os IDs usados nas operações seguintes.
No pedido **Substituir mapa PDF**, selecione o arquivo
`src/main/resources/seed/demonstracao.pdf` no campo multipart `arquivo`
se o Postman pedir o caminho local. O cadastro de expedição já traz esse
PDF em Base64 porque o modelo exige um plano com mapa desde a criação.
No PUT, omitir o mapa preserva o arquivo atual. O limite é 1 MiB.

### Onde encontrar cada requisito

Os pacotes abaixo ficam em `src/main/java/br/edu/ifpb/pweb3/javerna`.

| O que demonstrar | Onde olhar e o que explicar |
|---|---|
| CRUD e HTTP | `controller/CavernaController` e `controller/ExpedicaoController`. POST devolve 201 e Location, GET consulta, PUT atualiza e DELETE devolve 204. |
| Persistência e camadas | Os controllers recebem JSON, os serviços cuidam da transação e os repositórios estendem JpaRepository. A expedição recebe o ID da caverna; o serviço busca a entidade e mantém o vínculo nos dois lados. |
| DTOs e validação | `dto/CavernaEntrada` e `dto/ExpedicaoEntrada` definem campos aceitos. `@Valid` verifica a entrada e o plano. O BeanUtils do Spring copia campos compatíveis. A resposta de expedição traz o ID da caverna e deixa os bytes para a rota de download. |
| Regras do domínio | `service/ExpedicaoService` verifica datas, limite de participantes e troca de caverna. Uma expedição com setores ou coletas vinculados não pode passar para outra caverna. |
| Criteria e SQL | `repository/BuscaExpedicoesImpl` cria um predicado para cada filtro informado e combina os predicados com AND. A consulta seleciona os campos do DTO, ordena pelo ID e aplica paginação. A associação com caverna é muitos-para-um: cada expedição tem uma caverna, então o join não multiplica a linha. Compare o SQL de listar sem filtros e com filtros no terminal. |
| Respostas de erro | `exception/ApiExceptionHandler` trata validação (400), recurso inexistente (404) e conflito (409). Os filtros de segurança também geram JSON para 401 e 403. |
| Login e JWT | `security/LoginController` autentica usuário e senha, depois assina um JWT válido por uma hora. `SegurancaConfig` verifica a assinatura e a validade a cada pedido. A chave é gerada na inicialização; reiniciar requer novo login. A demonstração usa uma instância da aplicação. |
| Perfis | O Spring Security mantém dois usuários em memória com senhas codificadas em BCrypt. As senhas vêm do ambiente para permitir repetir a demonstração. `consulta` lê e `admin` também escreve. A cadeia de filtros protege as rotas e há `@PreAuthorize` na criação de expedição e no upload. |
| Arquivo | PUT e GET em `/api/expedicoes/{id}/mapa`. O serviço verifica tamanho e assinatura inicial de PDF e usa o mapa do plano de segurança existente. |
| Testes | `mvn test` roda os testes com PostgreSQL temporário. Para executar também a coleção no teste HTTP, defina `JAVERNA_NEWMAN_CLI` com o caminho do arquivo `bin/newman.js` do Newman e tenha o Node no PATH. |

## Etapa 1 — modelo JPA

Projeto desenvolvido na disciplina de Programação para a Web 3 do curso de
Engenharia de Software do IFPB.

O Javerna representa o domínio de expedições científicas em cavernas. O modelo
inclui cavernas, setores de pesquisa, participantes, equipamentos, coletas e
amostras.

Modelo persistente e consultas JPA para o projeto de expedições científicas
subterrâneas, com transações JTA gerenciadas pelo Narayana.

## Tecnologias

- Java 17
- Jakarta Persistence 3.1
- Hibernate 6.4
- PostgreSQL
- Maven
- Lombok
- Jakarta Transactions 2.0.1 e Narayana 7.2.2

## Estrutura

- `doc/diagrama-de-classes.puml`: diagrama de classes do domínio;
- `src/main/resources/META-INF/persistence.xml`: configuração da unidade de
  persistência;
- `pom.xml`: dependências e configuração do projeto Maven.
- `src/main/java/br/edu/ifpb/pweb3/javerna/model`: entidades, tipos incorporáveis,
  enumerações, resultados das consultas e repositório;
- `src/main/java/br/edu/ifpb/pweb3/javerna/persistence`: transações e conexão JTA;
- `src/main/resources/META-INF/orm.xml`: consultas nomeadas;
- `doc/relatorio-tecnico.md`: justificativas do mapeamento e das consultas.

## Banco de dados

A unidade de persistência `javernaPU` está configurada para o banco `javerna`,
na porta `5432`. As credenciais podem ser alteradas no arquivo
`persistence.xml`. Crie o banco antes de executar a aplicação:

```sql
CREATE DATABASE javerna;
```

O Hibernate cria e atualiza as tabelas com `hibernate.hbm2ddl.auto=update`.

A conexão usa `PGXADataSource` e o driver transacional do Narayana. As operações
ficam dentro de `TransacaoJta.executar`, que abre a transação, associa o
`EntityManager`, confirma ou desfaz as alterações e fecha o contexto.

## Compilação

Com Java 17 e Maven instalados, execute:

```bash
mvn clean compile
```

Para listar expedições inteiramente contidas em um período:

```bash
mvn compile exec:java -Dexec.args="2026-01-01T00:00 2026-12-31T23:59 PLANEJADA"
```

Essa aplicação aceita as variáveis `JAVERNA_DB_URL`, `JAVERNA_DB_USER` e
`JAVERNA_DB_PASSWORD` para substituir as credenciais locais do `persistence.xml`.

## Carga inicial

Com o banco `javerna` criado e o PostgreSQL em execução:

```bash
mvn compile exec:java -Dexec.args="--povoar"
```

O comando usa a mesma conexão e as mesmas variáveis de ambiente da consulta.
Cria uma caverna, dois setores, um pesquisador, um guia, três equipamentos,
duas expedições com planos e participantes, duas coletas e duas amostras.
Todos os dados são fictícios, inclusive CPF, contatos e coordenadas.

- `DEMO-EXP-001`: concluída em 10/06/2026, com autorização, relatório, coletas
  e uma utilização de lanterna já devolvida;
- `DEMO-EXP-002`: planejada para 10/10/2026, sem coletas ou relatório;
- de 10/06/2026 às 09:00 até 17:00, apenas o medidor está disponível: a lanterna
  tem uma utilização no período e o rádio está em manutenção.

Os planos, a autorização e o relatório contêm um PDF demonstrativo de uma página,
sem mapa real ou assinatura. As fotografias das amostras ficam ausentes.
Os IDs são gerados pelo banco; localize as expedições pelos códigos acima.

A carga inteira usa uma transação JTA. Ao executar novamente, se as duas
expedições já existirem, o comando não insere nem altera registros. Se apenas
uma existir, ele interrompe a operação para revisão manual. Códigos ou CPFs
conflitantes também provocam rollback, sem apagar dados existentes.

## Testes

```bash
mvn clean verify
```

Os testes iniciam um PostgreSQL temporário em uma porta livre e encerram o banco
ao terminar. Não precisam de Docker nem usam o banco `javerna`. A primeira
execução baixa os binários do PostgreSQL pelo Maven.

São verificados commit e rollback JTA, as seis consultas, quantidade de SELECTs,
ausência de binários nas listagens, herança, cascatas, remoção de órfãos e
restrições de integridade. Os resultados ficam em `target/surefire-reports/`;
o esquema e o SQL capturado são regenerados em `target/schema-postgresql.sql`
e `target/consultas-verificadas.sql`.
