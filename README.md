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
