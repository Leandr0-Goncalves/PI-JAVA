# Modelagem JPA do almoxarifado

```mermaid
erDiagram
    DEPARTMENTS o|--o{ APP_USERS : vincula
    APP_USERS ||--o{ REQUISITIONS : solicita
    DEPARTMENTS o|--o{ REQUISITIONS : identifica
    REQUISITIONS ||--|{ REQUISITION_ITEMS : contem
    MATERIALS ||--o{ REQUISITION_ITEMS : referencia
    MATERIALS ||--o{ MATERIAL_LOTS : possui
    MATERIALS ||--o{ STOCK_MOVEMENTS : movimenta
    APP_USERS ||--o{ STOCK_MOVEMENTS : registra
    MATERIAL_LOTS o|--o{ STOCK_MOVEMENTS : origina
    REQUISITIONS o|--o{ STOCK_MOVEMENTS : gera
    APP_USERS o|--o{ AUDIT_LOGS : executa
    APP_USERS o|--o{ REQUISITIONS : revisa
```

## Cardinalidade, proprietário e chave estrangeira

| Regra de negócio | Entidade proprietária / anotação | Coluna FK | Lado inverso |
|---|---|---|---|
| Um setor tem vários usuários; usuário pode estar sem setor | `User.department`, `@ManyToOne` | `app_users.department_id` | `Department.users`, `@OneToMany(mappedBy="department")` |
| Usuário pode criar várias requisições | `Requisition.requester`, `@ManyToOne` obrigatório | `requisitions.requester_id` | `User.requisitions`, `mappedBy="requester"` |
| Requisição tem setor opcional para administrador | `Requisition.department` | `requisitions.department_id` | Navegação pela requisição |
| Requisição contém itens com material e quantidade | `RequisitionItem.requisition`, `@ManyToOne` | `requisition_items.requisition_id` | `Requisition.items`, `mappedBy="requisition"` |
| Um material participa de vários itens de requisição | `RequisitionItem.material`, `@ManyToOne` | `requisition_items.material_id` | Consulta pelos itens |
| Material pode ter vários lotes | `MaterialLot.material`, `@ManyToOne` | `material_lots.material_id` | `Material.lots`, `mappedBy="material"` |
| Material tem histórico de movimentações | `StockMovement.material`, `@ManyToOne` | `stock_movements.material_id` | `Material.movements`, `mappedBy="material"` |
| Movimentação registra usuário e, quando existente, lote e requisição | Associações `@ManyToOne` em `StockMovement` | `user_id`, `lot_id`, `requisition_id` | Navegação na movimentação |
| Revisão identifica o administrador responsável | `Requisition.reviewedBy`, `@ManyToOne` | `requisitions.reviewed_by` | Navegação pela requisição |
| Auditoria identifica o ator da ação | `AuditLog.actor`, `@ManyToOne` | `audit_logs.actor_id` | Consulta de auditoria |

O lado proprietário contém `@JoinColumn` e escreve a FK. `mappedBy` identifica o atributo do proprietário; não cria outra FK ou tabela. `BaseEntity` é uma `@MappedSuperclass`: reaproveita ID e datas, sem uma tabela própria.

## Associação com atributos

Requisição e material têm uma associação muitos-para-muitos no domínio, implementada por `RequisitionItem`, porque cada vínculo possui `quantity`. A chave única `(requisition_id, material_id)` evita repetir o mesmo produto. A quantidade deve ser maior que zero.

`cascade=ALL` e `orphanRemoval=true` são usados exclusivamente entre requisição e seus itens. Excluir um usuário, material ou setor não deve apagar o histórico por cascata. O DELETE de material é lógico: altera `active` para falso.

## Fluxo relacional completo

1. O administrador cadastra um usuário com `departmentId`. `AdminService` verifica o setor e associa a entidade `Department`.
2. O solicitante envia `items` com `materialId` e `quantity`. `RequisitionService` associa solicitante, setor, requisição, itens e materiais.
3. O DTO devolve nomes e IDs necessários à tela. Ele não serializa as coleções inversas JPA.
4. Na aprovação, `RequisitionService` bloqueia a requisição e os materiais em ordem de ID, valida todos os itens, consome os lotes por validade e registra movimentos e auditoria em uma transação.
5. Falha em qualquer item impede a aprovação integral. Nova revisão de uma requisição já analisada devolve 409.

## Consultas para demonstrar no H2

```sql
SELECT u.id, u.name, d.name AS setor
FROM app_users u LEFT JOIN departments d ON d.id = u.department_id;

SELECT r.id, u.name AS solicitante, d.name AS setor, r.status,
       m.name AS material, i.quantity
FROM requisitions r
JOIN app_users u ON u.id = r.requester_id
LEFT JOIN departments d ON d.id = r.department_id
JOIN requisition_items i ON i.requisition_id = r.id
JOIN materials m ON m.id = i.material_id;

SELECT m.name, m.current_stock, l.lot_number, l.expiration_date, l.current_quantity
FROM materials m JOIN material_lots l ON l.material_id = m.id;

SELECT m.name, s.type, s.quantity, s.requisition_id, s.lot_id, u.name
FROM stock_movements s
JOIN materials m ON m.id = s.material_id
JOIN app_users u ON u.id = s.user_id
ORDER BY s.created_at DESC;
```

## Integridade e serialização

FKs são geradas pelo JPA. Restrições impedem saldo/lote negativo e quantidade não positiva; nomes de setores e e-mails são únicos. Bloqueios pessimistas de material serializam entradas e saídas concorrentes. Coleções e entidades não são devolvidas diretamente: os mappers produzem records específicos, evitando ciclos, carregamentos fora da transação e exposição de hashes de senha.
