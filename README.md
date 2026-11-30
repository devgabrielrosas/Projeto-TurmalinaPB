# TurmalinaPB

Projeto Java para gestão de cavernas e expedições com Spring Boot, Spring MVC, Spring Data JPA e PostgreSQL.

## Configurar o banco

Use Java 17 ou superior, Maven e uma instância PostgreSQL. Crie o banco `turmalinapb` e use um usuário com acesso para criar e atualizar suas tabelas. Em um banco local de desenvolvimento, por exemplo, um administrador pode executar estes comandos no `psql`:

```sql
CREATE ROLE turmalina LOGIN;
\password turmalina
CREATE DATABASE turmalinapb OWNER turmalina;
```

Defina as variáveis no mesmo terminal usado para iniciar a aplicação. Substitua o valor de exemplo da senha pela senha do seu usuário local. `DB_URL` é opcional e o padrão é `jdbc:postgresql://localhost:5432/turmalinapb`.

```bash
export DB_USER=turmalina
export DB_PASSWORD='sua-senha-local'
```

No PowerShell:

```powershell
$env:DB_USER = 'turmalina'
$env:DB_PASSWORD = 'sua-senha-local'
```

Defina também `APP_JWT_SECRET` em todos os comandos de inicialização. Ela deve ser uma chave de pelo menos 32 bytes codificada em Base64. Para executar o perfil `carga-inicial`, defina `APP_DEMO_PASSWORD` com a senha dos usuários de demonstração.

```bash
export APP_JWT_SECRET="$(openssl rand -base64 32)"
export APP_DEMO_PASSWORD='senha-local-de-demonstracao'
```

No PowerShell:

```powershell
$chaveJwt = New-Object byte[] 32
$gerador = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$gerador.GetBytes($chaveJwt)
$gerador.Dispose()
$env:APP_JWT_SECRET = [Convert]::ToBase64String($chaveJwt)
$env:APP_DEMO_PASSWORD = 'senha-local-de-demonstracao'
```

## Compilar e executar

```console
cd projetopweb3
mvn clean package
java -jar target/projetopweb3-1.0-SNAPSHOT.jar
```

O servidor usa a porta `8080` por padrão. O Hibernate cria ou atualiza as tabelas na inicialização, usando a configuração `ddl-auto=update` para o ambiente de desenvolvimento.

## Carregar dados e demonstrar consultas

Com o JAR compilado, ative os perfis abaixo para executar a carga inicial e a demonstração em processos sem servidor HTTP.

```console
java -jar target/projetopweb3-1.0-SNAPSHOT.jar --spring.main.web-application-type=none --spring.profiles.active=carga-inicial
java -jar target/projetopweb3-1.0-SNAPSHOT.jar --spring.main.web-application-type=none --spring.profiles.active=demonstrar-consultas --spring.jpa.show-sql=true
```

A carga verifica se a expedição de referência já existe antes de gravar os dados de exemplo. A demonstração imprime os resultados das consultas nomeadas e o tamanho dos arquivos binários recuperados.

## Testar pelo Swagger UI

Com a carga inicial executada e o servidor em execução, abra o [Swagger UI](http://localhost:8080/swagger-ui/index.html). A especificação em JSON fica em [`/v3/api-docs`](http://localhost:8080/v3/api-docs).

1. Abra `POST /api/auth/login` no grupo **Autenticação**. Clique em **Try it out** e informe `login` e `senha`. A carga cria os usuários `consulta`, `pesquisador` e `admin` com a senha inicial definida em `APP_DEMO_PASSWORD`.
2. Copie o campo `token` da resposta. Clique em **Authorize** e cole o valor no campo `bearerAuth`, sem o prefixo `Bearer`.
3. Teste `GET /api/cavernas` ou `GET /api/expedicoes`. Para criar, alterar, excluir ou enviar um mapa, autentique-se como `pesquisador` ou `admin`.
4. Em `POST /api/expedicoes/{id}/mapa`, informe o ID e selecione um arquivo no campo `arquivo`. Use `GET /api/expedicoes/{id}/mapa` para baixar o binário.

## Consultar expedições com filtros

`GET /api/expedicoes` retorna uma página de resumos usando Criteria API. Todos os filtros são opcionais e, quando combinados, precisam ser satisfeitos simultaneamente.

| Parâmetro | Descrição |
| --- | --- |
| `situacao` | `PLANEJADA`, `AUTORIZADA`, `EM_ANDAMENTO`, `CONCLUIDA` ou `CANCELADA` |
| `inicioDe` | Limite inferior inclusivo de `inicioPrevisto`, no formato `2026-01-01T00:00:00` |
| `inicioAte` | Limite superior inclusivo de `inicioPrevisto`, no mesmo formato; deve ser igual ou posterior a `inicioDe` |
| `cavernaId` | Identificador positivo da caverna |
| `orcamentoMinimo` | Orçamento aprovado mínimo inclusivo, não negativo, com até 12 dígitos inteiros e 2 decimais; exemplo: `1500.00` |
| `dificuldadeSetor` | Exige pelo menos um setor abrangido com nível `BAIXO`, `MODERADO`, `ALTO` ou `EXTREMO` |

Os parâmetros `page`, `size` e `sort` controlam a paginação e a ordenação. A primeira página é `0`, o tamanho padrão é `20` e a ordem padrão é `id,asc`. Podem ser usados vários parâmetros `sort`, com direção `asc` ou `desc`. Os campos permitidos são `id`, `codigo`, `titulo`, `inicioPrevisto`, `terminoPrevisto`, `orcamentoAprovado`, `situacao`, `caverna.id` e `caverna.nome`. O identificador é usado para desempatar a ordenação.

Exemplos de requisições:

```http
GET /api/expedicoes
GET /api/expedicoes?situacao=AUTORIZADA&inicioDe=2026-01-01T00:00:00&inicioAte=2026-12-31T23:59:59&cavernaId=1&orcamentoMinimo=1500.00
GET /api/expedicoes?dificuldadeSetor=ALTO&page=0&size=10&sort=caverna.nome,asc&sort=inicioPrevisto,desc
```

Cada resumo contém `id`, `codigo`, `titulo`, `cavernaId`, `cavernaNome`, `inicioPrevisto`, `terminoPrevisto`, `orcamentoAprovado` e `situacao`. A resposta usa `content` e os metadados de `page` (`size`, `number`, `totalElements` e `totalPages`). Uma busca sem resultados retorna `200` com conteúdo vazio. Filtros inválidos, período invertido e ordenação não suportada retornam `400` no formato de erro da API.

A projeção consulta somente os campos exibidos, sem carregar entidades completas, coleções ou arquivos binários. `DISTINCT` e `COUNT(DISTINCT id)` evitam duplicar expedições e inflar a contagem quando vários setores atendem ao filtro. Sem filtro de dificuldade, a busca também inclui expedições sem setores.

Para inspecionar o SQL na demonstração, inicie o servidor com `--spring.jpa.show-sql=true --spring.jpa.properties.hibernate.format_sql=true` e execute as requisições autenticadas. `ExpedicaoController` expõe a consulta e `ExpedicaoService` delega a busca ao repositório customizado.
