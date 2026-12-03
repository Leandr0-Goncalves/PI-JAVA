# API REST

Base: `http://localhost:8080`. Respostas em JSON, erros no formato `{ "message": "..." }`.

Faça login primeiro e mantenha o cookie `pi_java_session`, como fazem navegador, Postman e Insomnia. Para POST, PATCH, PUT e DELETE, envie `X-Requested-With: XMLHttpRequest`. Quando há corpo, use `Content-Type: application/json`. O cabeçalho protege as operações contra envio por formulários externos; o servidor também confere a origem e não libera CORS.

## Endpoints

| Método e rota | Perfil | Resultado |
|---|---|---|
| `GET /hello` | Público | Texto `Hello, World!` |
| `GET /api/health` | Público | Estado do backend |
| `POST /api/auth/login` | Público | Autentica e cria sessão; 200 ou 401 |
| `GET /api/auth/me` | Autenticado | Usuário atual, sem senha/hash |
| `POST /api/auth/logout` | Qualquer sessão | Encerra sessão; 204 |
| `GET /api/dashboard` | Autenticado | Totais e resumos |
| `GET /api/materials` | Autenticado | `{ materials: [...] }` |
| `GET /api/materials/{id}` | Autenticado | `{ material: {...} }` ou 404 |
| `POST /api/materials` | Admin/almoxarifado | Cria material; 201 e `Location` |
| `PUT /api/materials/{id}` / `PATCH /api/materials/{id}` | Admin/almoxarifado | Atualiza cadastro completo; 200 |
| `DELETE /api/materials/{id}` | Admin/almoxarifado | Desativa material; 204 |
| `GET /api/materials/low-stock` | Autenticado | Materiais ativos no limite ou abaixo do mínimo |
| `POST /api/materials/entries` | Admin/almoxarifado | Entrada por lote; 201 |
| `GET /api/materials/{id}/lots` | Autenticado | Array de lotes |
| `POST /api/materials/{id}/movements` | Admin/almoxarifado | Saída manual (`type: exit`); 201 |
| `GET /api/materials/{id}/movements` | Autenticado | Histórico daquele material |
| `GET /api/requisitions/materials` | Autenticado | Materiais ativos e disponibilidade |
| `POST /api/requisitions` | Autenticado | Cria requisição pendente; 201 |
| `GET /api/requisitions/mine` | Solicitante | Somente as próprias requisições |
| `GET /api/requisitions` | Admin/almoxarifado | Requisições recebidas |
| `GET /api/requisitions/{id}` | Admin/almoxarifado ou proprietário | Requisição e itens associados |
| `GET /api/requisitions/pending/count` | Admin/almoxarifado | Contagem de pendentes |
| `POST /api/requisitions/{id}/review` | Admin | Aprova integralmente ou recusa |
| `GET /api/users` / `GET /api/users/{id}` | Admin | Usuários e associação ao setor |
| `POST /api/users` | Admin | Cria usuário; 201 |
| `PATCH /api/users/{id}` / `PUT /api/users/{id}` | Admin | Atualiza campos informados |
| `GET /api/departments` / `GET /api/departments/{id}` | Admin | Setores |
| `POST /api/departments` | Admin | Cria setor; 201 |
| `PATCH /api/departments/{id}` / `PUT /api/departments/{id}` | Admin | Atualiza campos informados |
| `GET /api/movements` | Autenticado | Histórico agregado e paginado |
| `GET /api/audit?limit=100` | Admin | Registros de auditoria; máximo 250 |

`PUT` de usuário/setor segue a atualização dos campos enviados do PI; para material, envie o cadastro completo. `departmentId: null` remove a associação; ausência de `departmentId` mantém o setor. Requisição não reserva estoque: a disponibilidade é conferida novamente durante a aprovação.

## Material

```json
{
  "name": "Arroz branco",
  "description": "Pacote de 5 kg",
  "unit_type": "measure",
  "unit": "kg",
  "unit_amount": 5,
  "size": null,
  "perishable": true,
  "minimum_stock": 20
}
```

Para tamanho: `unit_type: "size"`, `size: "M"`, `unit: null`, `unit_amount: null`. Medidas aceitas: `kg`, `g`, `L`, `ml`. Tamanhos: `P`, `M`, `G`, `GG`, `XG`, `XXG`. Quantidades e saldos são inteiros; o conteúdo da embalagem pode ser decimal. `current_stock` não é alterado pelo cadastro: use entrada e saída.

## Requisição e revisão

```json
{"items": [{"materialId": 1, "quantity": 2}]}
```

```json
{"status": "approved", "comment": "Conferido pelo almoxarifado"}
```

Também é aceita a decisão `rejected`. Somente requisições pendentes podem ser revistas. A aprovação insuficiente ou repetida devolve 409. Os itens usam referências a materiais existentes; os DTOs devolvem nomes/unidades, sem ciclos JPA.

## Histórico e PDF

Exemplo de consulta:

```text
/api/movements?from=2026-12-01T03:00:00.000Z&to=2027-01-01T03:00:00.000Z&bucket=day&timeZone=America%2FSao_Paulo&page=1&pageSize=50
```

O início é inclusivo; o fim é exclusivo. `bucket` aceita `hour`, `day`, `month`. `pageSize` deve estar entre 1 e 1000. A API devolve `movements`, `summary`, `buckets`, `topExited`, `topRequested`, `page` e `pageSize`.

Como no PI original, usuários autenticados podem consultar movimentos do estoque; a lista de mais requisitados é limitada às próprias requisições quando o perfil é solicitante. O PDF é montado na interface, carregando todas as páginas do período. Não existe um endpoint de PDF no backend.

## Códigos de erro

| Código | Significado |
|---|---|
| 400 | Campos inválidos, JSON incorreto, data/quantidade inválida |
| 401 | Sem sessão, credenciais inválidas, sessão revogada ou usuário inativo |
| 403 | Perfil sem permissão, origem externa ou proteção da requisição ausente |
| 404 | Registro ou rota inexistente |
| 409 | Duplicidade, falta de estoque, revisão repetida ou disputa de atualização |
| 429 | Limite de tentativas de login |
