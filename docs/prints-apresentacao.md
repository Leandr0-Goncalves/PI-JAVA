# Prints para apresentar o PI-JAVA

Roteiro baseado nas aulas do Notion: projeto Maven, rotas REST, listagem, busca por ID, gravação, entidades, repositórios, configuração, seeding, H2, services, CRUD, DTOs, mappers, validação e relacionamentos JPA.

## Preparar uma demonstração reproduzível

Na pasta `PI-JAVA`, execute:

```cmd
iniciar.cmd -Avaliacao
```

Abra `http://localhost:8080` e entre como administrador com `adm@gmail.com` e a senha cadastrada. O perfil `avaliacao` usa um banco em memória novo a cada execução e já inclui a conta do Leandro. Para manter os dados entre execuções, use `iniciar.cmd` com o perfil local padrão.

Faça os prints da interface, dos trechos Java e das respostas JSON que participam da mesma operação. Nos prints de código, mantenha o nome do arquivo e o caminho de pacotes visíveis.

## Sequência principal dos prints

| Ordem | O que capturar | O que explicar |
|---|---|---|
| 1 | Explorer do VS Code com `src/main/java/br/edu/fatec/pijava` aberto e `pom.xml` mostrando Java 21, Spring Boot e dependências | Projeto Maven e separação em `controllers`, `services`, `repositories`, `entities`, `dtos` e `mappers` |
| 2 | `HelloController.java` e o navegador em `/hello` | `@RestController`, `@GetMapping` e a primeira rota REST |
| 3 | `Material.java`, `BaseEntity.java` e `MaterialRepository.java` | `@Entity`, tabela, ID gerado, herança e `JpaRepository` |
| 4 | Trechos de `MaterialController.create`, `MaterialService.save`, `Requests.MaterialInput` e `ApiMapper.copy/material` | Caminho do cadastro, JSON de entrada, regras, persistência e DTO de saída |
| 5 | Tela `/produtos` após cadastrar um material e requisição `POST /api/materials` com resposta 201 na aba Network ou no cliente REST | Cadastro real do produto e identificação do registro criado |
| 6 | `GET /api/materials` e `GET /api/materials/<id>` com o produto criado | Listagem, busca por ID e uso de `@PathVariable` |
| 7 | Tela `/entradas` e consulta de lotes em `/estoque/consulta` após receber 20 unidades | Associação material–lote e atualização do saldo |
| 8 | Tela `/nova-requisicao` com o material e quantidade 5; depois `/pendentes` com o pedido expandido | Criação da requisição, seus itens e estado pendente |
| 9 | `Requisition.items`, `RequisitionItem.requisition/material` e `RequisitionService.create` | `@OneToMany`, `mappedBy`, `@ManyToOne`, `@JoinColumn` e quantidade no item |
| 10 | Pedido aprovado e estoque do mesmo material antes/depois: 20 → 15 | Decisão, transação e baixa correspondente aos itens aprovados |
| 11 | H2 Console com tabelas e consulta que una requisição, itens e materiais | Persistência relacional, chaves estrangeiras e ligação entre o JSON e o banco |
| 12 | Entrada inválida na API com resposta 400 e trecho `@Valid` / `Requests.MaterialInput` | Bean Validation e tratamento de erro no backend |

As ordens 3, 4 e 9 podem render mais de uma captura para manter o código legível. Mostre um bloco por imagem, com as anotações e o comentário explicativo.

## Um exemplo único para ligar todos os prints

1. Cadastre **Detergente apresentação**, medida **ml**, conteúdo **500**, mínimo **5** e validade **não**.
2. Anote o ID retornado. O cadastro começa com saldo zero.
3. Registre uma entrada de **20 unidades**, lote **AULA-01**.
4. Consulte o estoque e os lotes. Faça o print do saldo **20**.
5. Crie uma requisição de **5 unidades** desse mesmo material.
6. Abra **Requisições recebidas**, expanda o pedido e capture o estado pendente.
7. Aprove o pedido e capture o estado aprovado.
8. Volte ao estoque e aos lotes. Capture o saldo **15**.
9. Confira no histórico a entrada de **20** e a saída de **5** associada à requisição.

Essa sequência evidencia que cadastrar o material, registrar uma entrada e aprovar uma requisição são operações diferentes. A criação do pedido mantém o saldo; a aprovação realiza a baixa.

## Caminho do cadastro de produto

```text
Tela Cadastro de materiais
  → frontend/src/features/materials/MaterialsPage.tsx: handleSave
  → frontend/src/api.ts: acrescenta /api ao caminho
  → POST /api/materials
  → controllers/MaterialController.java: create
  → services/MaterialService.java: save
  → mappers/ApiMapper.java: copy
  → repositories/MaterialRepository.java: saveAndFlush
  → tabela MATERIALS no H2
  → mappers/ApiMapper.java: material
  → resposta HTTP 201 em JSON
  → atualização da lista na tela
```

O frontend chama `api('/materials')`; a função de comunicação acrescenta `/api`. No controller, `@RequestMapping("/api/materials")` define a base, e `@PostMapping` escolhe o método HTTP. Na busca por ID, `@GetMapping("/{id}")` recebe o identificador por `@PathVariable`.

## Caminho da requisição

```text
Tela Nova requisição
  → POST /api/requisitions
  → RequisitionController.create
  → RequisitionService.create
  → REQUISITIONS e REQUISITION_ITEMS
  → estado pending

Administrador aprova o pedido
  → POST /api/requisitions/<id>/review
  → RequisitionController.review
  → RequisitionService.review
  → StockService.consume
  → baixa em MATERIALS e MATERIAL_LOTS
  → gravação em STOCK_MOVEMENTS
  → estado approved
```

Explique que o item é uma entidade própria porque o vínculo entre material e requisição contém a quantidade. `RequisitionItem` guarda as duas chaves estrangeiras. `Requisition.items` usa `mappedBy="requisition"` para indicar o lado proprietário.

## Print da API

Pode ser feito no Postman, Insomnia, REST Client ou na aba **Network** do navegador. Capture o método, a URL, o JSON enviado, o status HTTP e a resposta. A aba Network registra as chamadas realizadas pelas telas.

Para chamadas manuais de alteração, mantenha o cookie recebido no login e envie:

```http
Content-Type: application/json
X-Requested-With: XMLHttpRequest
```

Para demonstrar `@Valid`, envie um JSON inválido diretamente à API. O formulário pode impedir o envio antes de chegar ao backend. Exemplo para `POST /api/materials`, usando a sessão do administrador:

```json
{
  "name": "",
  "unit_type": "measure",
  "unit": "ml",
  "unit_amount": 500,
  "perishable": false,
  "minimum_stock": -1
}
```

A resposta esperada é **HTTP 400**, acompanhada das mensagens de validação.

## Print do banco e das chaves estrangeiras

Abra `http://localhost:8080/h2-console`. No perfil de avaliação, use JDBC URL `jdbc:h2:mem:avaliacao`, usuário `sa` e senha vazia. No perfil local, copie a JDBC URL de `src/main/resources/application-local.properties`.

Consulta do pedido com os seus materiais:

```sql
SELECT r.id AS requisicao, r.status, u.name AS solicitante,
       m.name AS material, i.quantity AS quantidade
FROM requisitions r
JOIN app_users u ON u.id = r.requester_id
JOIN requisition_items i ON i.requisition_id = r.id
JOIN materials m ON m.id = i.material_id
ORDER BY r.id, i.id;
```

Consulta do saldo total e dos lotes:

```sql
SELECT m.id, m.name, m.current_stock AS saldo_total,
       l.lot_number, l.current_quantity AS saldo_lote
FROM materials m
JOIN material_lots l ON l.material_id = m.id
ORDER BY m.id, l.id;
```

Mostre as colunas `requester_id`, `requisition_id`, `material_id` e `lot_id` nos trechos JPA correspondentes. Relacione cada chave à tabela que ela referencia.

## Prints complementares

- **CRUD completo:** produto editado com PUT/PATCH e desativação com DELETE 204; o histórico permanece vinculado.
- **Configuração e seeding:** `application-avaliacao.properties`, `data.sql` e `DemoDataInitializer.run` explicam o banco e os dados iniciais.
- **Transação:** `@Transactional`, a conferência de todos os itens em `RequisitionService.review` e o consumo dos lotes em `StockService.consume`.
- **Regras:** tentativa de aprovar novamente o mesmo pedido devolve 409; saldo insuficiente impede a aprovação.
- **Histórico e PDF:** movimentações do exemplo e o relatório com a entrada e a saída.
- **Testes:** terminal após `mvnw.cmd test`, com os 17 testes aprovados.

## Frases curtas para acompanhar a apresentação

- “O controller recebe a chamada HTTP.”
- “O service aplica as regras de negócio.”
- “O repository acessa os dados pelo JPA.”
- “O DTO define o JSON de entrada ou saída.”
- “O mapper converte o DTO e a entidade.”
- “O item guarda o material e a quantidade do pedido.”
- “A aprovação atualiza saldo, lote e histórico na mesma transação.”

O [roteiro das aulas](roteiro-notion.md) relaciona cada etapa aos links do Notion. A [modelagem JPA](modelagem-jpa.md) detalha as cardinalidades e as chaves estrangeiras.
