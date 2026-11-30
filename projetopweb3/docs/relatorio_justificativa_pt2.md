## Consulta dinâmica com Criteria API

`ExpedicaoRepositoryImpl` implementa a busca customizada com `EntityManager`, `CriteriaBuilder` e `CriteriaQuery`. A consulta combina com `AND` apenas os filtros informados. Situação, período, caverna, orçamento mínimo e dificuldade do setor são opcionais. Os limites de período e orçamento são inclusivos.

- **Resumo.** A consulta seleciona apenas os campos de `ExpedicaoResumoResponse` e usa um `JOIN` com caverna para obter seu ID e nome. O `JOIN` com setores entra apenas no filtro por dificuldade.
- **Duplicidades.** Vários setores podem corresponder ao mesmo filtro. `DISTINCT` mantém uma linha por expedição e `COUNT(DISTINCT id)` calcula o total com os mesmos filtros.
- **Paginação.** O banco aplica a ordenação e o limite da página. A ordenação aceita campos do resumo e usa o ID para desempatar.

Na demonstração, compare o SQL gerado pelo Hibernate com e sem `dificuldadeSetor` para mostrar como mudam os `JOIN`s e o `WHERE`. [Comandos no README](../../README.md#consultar-expedições-com-filtros)

## Autenticação com Spring Security e JWT

Adotamos Bearer JWT para que cada requisição autenticada leve a identificação do usuário e seu perfil, sem manter uma sessão no servidor. No `POST /api/auth/login`, o Spring Security consulta o usuário no PostgreSQL e verifica a senha com `BCryptPasswordEncoder`. O banco armazena o hash da senha.

Após o login, `JwtService` emite um token assinado com HS256, válido por 15 minutos. A chave vem da variável `APP_JWT_SECRET`. Nas requisições seguintes, o cliente envia `Authorization: Bearer <token>` e o Spring Security valida a assinatura, o emissor e a expiração antes de aplicar as permissões do perfil.

## Política de acesso

O login e a documentação OpenAPI e Swagger UI têm acesso público. Os endpoints de cavernas, expedições e mapas exigem autenticação. A política separa quem consulta de quem pode alterar os dados.

| Perfil | Permissões |
| --- | --- |
| `CONSULTA` | Consultar cavernas e expedições e baixar o mapa. |
| `PESQUISADOR` | Consultar, criar, atualizar e excluir cavernas e expedições, além de enviar e baixar o mapa. |
| `ADMINISTRADOR` | Possui as mesmas permissões de `PESQUISADOR` nas operações expostas. |

A `SecurityFilterChain` aplica as regras por rota e método HTTP. A criação e a exclusão de expedições também usam `@PreAuthorize`. A API retorna `401` quando a autenticação falha ou está ausente e `403` quando o usuário está autenticado e seu perfil não permite a operação.
