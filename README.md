# serverest-api-tests

[![API Tests](https://github.com/antonio-basilio/serverest-api-tests/actions/workflows/api-tests.yml/badge.svg)](https://github.com/antonio-basilio/serverest-api-tests/actions/workflows/api-tests.yml)

Testes automatizados da API [ServeRest](https://serverest.dev) cobrindo o CRUD de usuários, desenvolvidos com Java, Rest Assured e JUnit 5. Os testes rodam em uma pipeline do GitHub Actions, que publica o relatório de execução como artefato.

## Tecnologias

| Ferramenta | Versão | Uso |
|---|---|---|
| Java | 17 | Linguagem |
| Maven | 3.8+ | Build e execução dos testes |
| Rest Assured | 5.5.0 | Requisições e validações da API |
| JSON Schema Validator | 5.5.0 | Validação do contrato das respostas |
| JUnit 5 | 5.11.0 | Estrutura e execução dos testes |
| Jackson | 2.17.2 | Serialização dos corpos das requisições |
| Maven Surefire Report | 3.2.5 | Relatório HTML dos testes |
| GitHub Actions | - | Pipeline de CI |

## Pré-requisitos

- Java 17 (JDK) instalado e configurado no `JAVA_HOME`
- Maven 3.8 ou superior
- Acesso à internet (os testes usam a API pública `https://serverest.dev`)

Para conferir as versões instaladas:

```bash
java -version
mvn -version
```

## Como executar

Clone o repositório e entre na pasta do projeto:

```bash
git clone https://github.com/antonio-basilio/serverest-api-tests.git
cd serverest-api-tests
```

Rodar todos os testes:

```bash
mvn test
```

Rodar apenas uma classe de testes:

```bash
mvn test -Dtest=CreateUserTest
```

Gerar o relatório HTML depois da execução:

```bash
mvn surefire-report:report-only
```

O relatório fica em `target/site/surefire-report.html`. Os resultados em XML ficam em `target/surefire-reports/`.

## Estrutura do projeto

```
src/test
├── java/com/serverest/api
│   ├── BaseTest.java              # URL base, log em caso de falha e limpeza dos dados após cada teste
│   ├── clients                    # Chamadas HTTP de cada recurso da API
│   │   ├── UserClient.java
│   │   ├── AuthClient.java
│   │   ├── ProductClient.java
│   │   └── CartClient.java
│   ├── factories                  # Criação da massa de dados dos testes
│   │   ├── UserFactory.java
│   │   ├── ProductFactory.java
│   │   └── CartFactory.java
│   └── users                      # Uma classe de testes por operação
│       ├── CreateUserTest.java
│       ├── ListUserTest.java
│       ├── GetUserByIdTest.java
│       ├── UpdateUserTest.java
│       └── DeleteUserTest.java
└── resources/schemas              # JSON Schemas usados na validação de contrato
```

### Padrões adotados

- **Clients (API Client):** cada recurso tem uma classe responsável pelas chamadas HTTP (endpoint, método, headers). Se um endpoint mudar, a alteração é feita em um único lugar.
- **Factories (Test Data Factory):** geram dados válidos para os testes. O email do usuário e o nome do produto recebem um UUID, então não há conflito entre execuções.
- **Testes negativos a partir de dados válidos:** cada cenário negativo parte de um usuário válido e altera ou remove apenas um campo. Assim fica claro o que está sendo testado.
- **Validação de contrato:** todas as respostas são validadas com JSON Schema. Os schemas usam `additionalProperties: false` para detectar campos inesperados e `minLength: 1` para não aceitar valores vazios.
- **Limpeza automática da base:** os clients registram o id de todo usuário, produto e carrinho criado com sucesso (status 201). Depois de cada teste, um `@AfterEach` no `BaseTest` exclui tudo o que foi registrado. Assim, nenhum teste precisa lembrar de limpar os próprios dados, e a limpeza acontece mesmo quando o teste falha.
- **Testes parametrizados:** cenários que só mudam o campo testado usam `@ParameterizedTest`.

## Casos de teste cobertos

São 28 testes, cobrindo os 5 endpoints e todos os códigos de resposta documentados no Swagger do ServeRest para as rotas de usuário.

### POST /usuarios (CreateUserTest)

| Cenário | Status esperado |
|---|---|
| Cadastrar usuário com dados válidos | 201 |
| Não cadastrar usuário com email já utilizado | 400 |
| Não cadastrar usuário com email inválido | 400 |
| Não cadastrar usuário com valor inválido em `administrador` | 400 |
| Não cadastrar usuário sem campo obrigatório (`nome`, `email`, `password`, `administrador`) | 400 |

### GET /usuarios (ListUserTest)

| Cenário | Status esperado |
|---|---|
| Listar todos os usuários e conferir se `quantidade` corresponde ao tamanho da lista | 200 |
| Filtrar usuários por campo (`_id`, `nome`, `email`, `password`, `administrador`) | 200 |
| Filtro sem nenhum resultado retorna lista vazia | 200 |

### GET /usuarios/{id} (GetUserByIdTest)

| Cenário | Status esperado |
|---|---|
| Buscar usuário existente e conferir todos os campos | 200 |
| Buscar usuário inexistente | 400 |

### PUT /usuarios/{id} (UpdateUserTest)

| Cenário | Status esperado |
|---|---|
| Atualizar usuário existente e conferir os novos dados | 200 |
| Atualizar um id inexistente cadastra um novo usuário | 201 |
| Não atualizar usuário com email já utilizado por outro usuário | 400 |
| Não atualizar usuário com email inválido | 400 |
| Não atualizar usuário sem campo obrigatório (`nome`, `email`, `password`, `administrador`) | 400 |

### DELETE /usuarios/{id} (DeleteUserTest)

| Cenário | Status esperado |
|---|---|
| Excluir usuário existente e confirmar que ele não é mais encontrado | 200 |
| Excluir usuário inexistente retorna "Nenhum registro excluído" | 200 |
| Não excluir usuário com carrinho cadastrado | 400 |

## Adaptações em relação ao desafio

- **Endpoints:** o desafio cita `/users`, mas o ServeRest usa `/usuarios`. Os testes usam o caminho real da API.
- **Autenticação JWT:** no ServeRest, as rotas de usuário não exigem token. O JWT é exigido nas rotas de produtos e carrinhos. Por isso, ele foi usado no cenário "Não excluir usuário com carrinho cadastrado": o teste faz login em `POST /login`, recebe o token e o envia no header `Authorization` para criar o produto e o carrinho.
- **Limite de 100 requisições por minuto:** a suíte completa faz cerca de 70 requisições, executadas em sequência (sem paralelismo), ficando abaixo do limite. O ServeRest público não aplica esse limite, então não foi criado um teste esperando o status 429. Em uma API que aplique a regra, esse cenário pode ser testado disparando mais de 100 requisições em um minuto.

## Pipeline de CI

A pipeline fica em `.github/workflows/api-tests.yml` e roda em todo push e pull request para a branch `main`, e também manualmente pela aba **Actions** (`workflow_dispatch`).

Etapas:

1. Baixa o código do repositório.
2. Configura o Java 17 com cache do Maven.
3. Executa `mvn test`.
4. Gera o relatório HTML com `mvn surefire-report:report-only`.
5. Publica o relatório como artefato, mesmo quando algum teste falha.

### Como acessar o relatório

1. Abra a aba **Actions** do repositório.
2. Clique na execução desejada.
3. Na seção **Artifacts**, baixe o arquivo `test-reports`.
4. Extraia o .zip inteiro e abra o `surefire-report.html` que está dentro da pasta `site`. As pastas `css` e `images` precisam ficar ao lado do HTML para o relatório abrir formatado. Os XML do Surefire ficam na pasta `surefire-reports`.

## Limitações conhecidas

- **Execução em paralelo:** os registros de ids criados usam listas simples, pensadas para execução sequencial. Para rodar os testes em paralelo, essas listas precisariam ser thread-safe.
- **API pública e compartilhada:** o ServeRest em `https://serverest.dev` é usado por outras pessoas ao mesmo tempo. Por isso, os testes não dependem de dados existentes: cada teste cria os próprios dados, com valores únicos.
