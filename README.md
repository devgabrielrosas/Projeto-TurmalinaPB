# Turmalina PB

API REST para gestão de cavernas e expedições científicas subterrâneas, desenvolvida na disciplina de Programação para Web III.

## Tecnologias

- Java 17, Spring Boot, Spring MVC e Spring Data JPA (Hibernate)
- PostgreSQL e Maven
- MapStruct, Lombok e Bean Validation
- Spring Security, JWT e BCrypt
- OpenAPI/Swagger e Postman

## 1. Pré-requisitos

- JDK 17 ou 21.
- Apache Maven 3.9.x.
- PostgreSQL em execução (pgAdmin opcional para administrar o banco).
- Git, caso o projeto seja clonado.
- Postman, caso seja utilizado para testar a API.

Verifique se o Java e o Maven estão configurados:

```bash
java -version
mvn -version
```

O Maven deve indicar que está utilizando um JDK compatível com o projeto.

## 2. Clonar o projeto

```bash
git clone https://github.com/devgabrielrosas/Projeto-TurmalinaPB.git
cd Projeto-TurmalinaPB/projetopweb3
```

Se já tiver baixado o projeto, basta abrir o terminal na pasta `projetopweb3`, onde está o `pom.xml`.

## 3. Criar o banco de dados

No pgAdmin, conecte-se ao PostgreSQL, abra o Query Tool do banco `postgres` e execute:

```sql
CREATE DATABASE turmalinapb;
```

Este passo é necessário apenas se o banco ainda não existir. Não é necessário criar as tabelas ou inserir os dados manualmente.

## 4. Configurar e executar a aplicação

### Windows (PowerShell)

Execute o bloco abaixo no terminal aberto dentro de `projetopweb3`:

```powershell
$env:DB_USER = "postgres"
$env:DB_PASSWORD = Read-Host "Senha do PostgreSQL"
$env:APP_DEMO_PASSWORD = Read-Host "Senha dos usuarios de demonstracao"

$chave = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($chave)
$rng.Dispose()
$env:APP_JWT_SECRET = [Convert]::ToBase64String($chave)

mvn spring-boot:run "-Dspring-boot.run.profiles=carga-inicial"
```

### Linux ou macOS (Bash, com OpenSSL instalado)

```bash
export DB_USER=postgres
read -rs -p "Senha do PostgreSQL: " DB_PASSWORD; echo
export DB_PASSWORD
read -rs -p "Senha dos usuarios de demonstracao: " APP_DEMO_PASSWORD; echo
export APP_DEMO_PASSWORD
export APP_JWT_SECRET="$(openssl rand -base64 32)"

mvn spring-boot:run -Dspring-boot.run.profiles=carga-inicial
```

O Maven baixa as dependências, compila o projeto e inicia a aplicação. O Hibernate cria ou atualiza as tabelas e o perfil `carga-inicial` popula o banco com dados e usuários de demonstração.

A API estará disponível em `http://localhost:8080`.

### Observações

- Se utilizar outro usuário do PostgreSQL, altere `DB_USER` para o usuário que possui as permissões necessárias no banco.
- A URL padrão é `jdbc:postgresql://localhost:5432/turmalinapb`. Configure `DB_URL` somente se utilizar outro endereço, porta ou banco.
- A senha do PostgreSQL e a senha dos usuários da API são independentes.
- A senha de demonstração é utilizada na criação dos usuários; não redefine a senha dos usuários já cadastrados.
- As variáveis definidas pelos comandos acima valem para o terminal atual. Ao abrir outro terminal, execute novamente o bloco de inicialização. Uma nova chave JWT invalida os tokens anteriores.
- Não publique senhas, chaves JWT ou tokens no repositório.

Para encerrar a aplicação, utilize `Ctrl+C`.

## 5. Autenticação

A carga inicial disponibiliza os seguintes usuários:

| Login | Perfil | Permissões |
| --- | --- | --- |
| `consulta` | CONSULTA | Consultar, listar e baixar mapas |
| `pesquisador` | PESQUISADOR | Consultar, cadastrar, atualizar, excluir e manipular mapas |
| `admin` | ADMINISTRADOR | Consultar, cadastrar, atualizar, excluir e manipular mapas |

Os usuários são criados com a senha informada em `APP_DEMO_PASSWORD`, armazenada no banco como hash BCrypt.

Para autenticar, envie uma requisição `POST` para `/api/auth/login` com o corpo JSON:

```json
{
    "login": "admin",
    "senha": "sua-senha-de-demonstracao"
}
```

A resposta contém o token JWT, o tipo de autenticação e o tempo de validade. O token possui duração configurada de 900 segundos (15 minutos).

Nas requisições protegidas, envie o token no cabeçalho:

```http
Authorization: Bearer SEU_TOKEN
```

## 6. Testar pelo Swagger

Com a aplicação em execução, acesse:

- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI (JSON): http://localhost:8080/v3/api-docs

1. Abra `POST /api/auth/login` e clique em **Try it out**.
2. Informe o login e a senha de demonstração e execute a requisição.
3. Copie o valor do campo `token` da resposta.
4. Clique em **Authorize** e cole o token em `bearerAuth`, sem o prefixo `Bearer`.
5. Execute os endpoints desejados.

## 7. Testar pelo Postman

Caso tenha recebido a coleção de testes em JSON, importe-a pelo botão **Import** do Postman.

Para testar manualmente, utilize a URL base `http://localhost:8080` e o endpoint de login. Em cada requisição protegida, selecione **Authorization > Bearer Token** e informe o token recebido.

Gere um novo token quando ele expirar ou quando a aplicação for iniciada com uma nova chave JWT.

## 8. Endpoints

| Método | Endpoint | Operação |
| --- | --- | --- |
| POST | `/api/auth/login` | Autenticar usuário |
| GET | `/api/cavernas` | Listar cavernas |
| GET | `/api/cavernas/{id}` | Consultar caverna |
| POST | `/api/cavernas` | Cadastrar caverna |
| PUT | `/api/cavernas/{id}` | Atualizar caverna |
| DELETE | `/api/cavernas/{id}` | Excluir caverna |
| GET | `/api/expedicoes` | Listar e filtrar expedições |
| GET | `/api/expedicoes/{id}` | Consultar expedição |
| POST | `/api/expedicoes` | Cadastrar expedição |
| PUT | `/api/expedicoes/{id}` | Atualizar expedição |
| DELETE | `/api/expedicoes/{id}` | Excluir expedição |
| POST | `/api/expedicoes/{id}/mapa` | Enviar mapa da rota |
| GET | `/api/expedicoes/{id}/mapa` | Baixar mapa da rota |

Para enviar um mapa, utilize `multipart/form-data` com o campo `arquivo` do tipo arquivo. O tamanho máximo é de 10 MB.

## 9. Consulta de expedições com Criteria API

O endpoint `GET /api/expedicoes` permite combinar os seguintes filtros opcionais:

| Parâmetro | Descrição |
| --- | --- |
| `situacao` | PLANEJADA, AUTORIZADA, EM_ANDAMENTO, CONCLUIDA ou CANCELADA |
| `inicioDe` | Data e hora mínimas de início previsto (inclusive) |
| `inicioAte` | Data e hora máximas de início previsto (inclusive) |
| `cavernaId` | ID da caverna associada |
| `orcamentoMinimo` | Valor mínimo do orçamento aprovado |
| `dificuldadeSetor` | BAIXO, MODERADO, ALTO ou EXTREMO |

Exemplos:

```http
GET /api/expedicoes
GET /api/expedicoes?situacao=AUTORIZADA
GET /api/expedicoes?situacao=AUTORIZADA&orcamentoMinimo=1500.00
GET /api/expedicoes?inicioDe=2026-01-01T00:00:00&inicioAte=2026-12-31T23:59:59
GET /api/expedicoes?dificuldadeSetor=ALTO&page=0&size=10&sort=id,asc
```

As listagens aceitam os parâmetros `page`, `size` e `sort`. A paginação começa em `0`, com tamanho padrão de 20 registros e ordenação crescente por ID. Para expedições, os campos de ordenação permitidos são `id`, `codigo`, `titulo`, `inicioPrevisto`, `terminoPrevisto`, `orcamentoAprovado`, `situacao`, `caverna.id` e `caverna.nome`.

A consulta é implementada no repositório customizado com Criteria API, utilizando projeção para o DTO de resumo e contagem distinta para evitar duplicidade em pesquisas que envolvem setores.

Para visualizar o SQL produzido pelo Hibernate, substitua o comando de inicialização do passo 4 pelo seguinte (mantendo as variáveis de ambiente):

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=carga-inicial" "-Dspring-boot.run.arguments=--spring.jpa.show-sql=true --spring.jpa.properties.hibernate.format_sql=true"
```

## 10. Respostas HTTP

| Status | Significado |
| --- | --- |
| 200 | Consulta ou atualização realizada |
| 201 | Recurso criado |
| 204 | Exclusão ou operação sem corpo de resposta |
| 400 | Dados ou parâmetros inválidos |
| 401 | Credenciais ou token ausentes ou inválidos |
| 403 | Usuário sem permissão |
| 404 | Recurso não encontrado |
| 409 | Conflito de dados |
| 500 | Erro interno inesperado |

Os erros da API são tratados de forma global, com respostas JSON padronizadas.
