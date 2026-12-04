# Demonstração e domínio do código

Use `iniciar.cmd -Avaliacao` para ter o mesmo conjunto inicial de dados em cada apresentação. O perfil local preserva dados e serve para continuar o desenvolvimento.

A ordem recomendada das capturas está no [guia de prints para apresentação](prints-apresentacao.md).

## Percurso sugerido

1. Abra `/hello`: identifique `@RestController` e `@GetMapping`.
2. Entre com `admin@local.test` / `12345678`. Mostre dashboard, identidade visual e navegação preservados do PI.
3. Consulte os materiais. Mostre `MaterialController → MaterialService → MaterialRepository → Material`.
4. Cadastre material, atualize e busque pelo ID. Execute também o exemplo de entrada inválida de `api.http` para mostrar HTTP 400 e as anotações de Bean Validation.
5. Registre entrada com lote e validade. Consulte `/api/materials/{id}/lots` e a FK `material_lots.material_id` no H2.
6. Saia e entre com `solicitante@local.test` / `12345678`. Crie requisição com dois materiais e consulte suas solicitações.
7. Volte ao administrador, aprove a requisição e observe a baixa. Repetir a revisão deve retornar 409.
8. Mostre `Requisition.items` / `RequisitionItem.requisition` e a associação ao material. Explique por que existe uma entidade de item com quantidade.
9. Consulte o histórico e exporte PDF. Compare totais, movimentações e lotes.
10. Mostre os testes integrados com `mvnw.cmd test` e a referência do roteiro em `roteiro-notion.md`.

## Perguntas que cada integrante deve saber responder

- Onde fica a FK de setor do usuário e qual entidade é proprietária?
- O que `mappedBy` significa e por que ele não cria outra coluna?
- Por que requisição/material usa uma entidade de associação?
- Por que os DTOs não devolvem as coleções inversas e o hash da senha?
- Qual diferença entre persistência local e banco em memória de avaliação?
- Onde são validadas as quantidades e os perfis?
- O que acontece quando o saldo mudou entre solicitar e aprovar?
- Como `@Transactional` e o bloqueio do material mantêm saldo, lotes e histórico consistentes?
- Por que desativar um material preserva seu histórico?

## Decisões aplicadas ao PI

O backend é Java; a interface continua React, como permitido pelo projeto final do professor. H2 substitui o PostgreSQL nesta versão de avaliação e usa dados fictícios próprios. A identidade visual foi mantida pelo reaproveitamento dos componentes, estilos e ativos do PI.

A sessão Java é mantida pelo servidor e usa cookie HttpOnly. O backend confere o usuário ativo e a versão da sessão em cada requisição. Alterar senha/perfil ou desativar uma conta invalida sessões antigas. A API mantém os nomes de campos esperados pelas telas do PI.

Os requisitos avaliados são os que estão implementados e demonstráveis: aprovação integral ou recusa, entrada e saída de estoque, lotes e histórico. Fluxos futuros como aprovação parcial e entrega separada não são apresentados como implementados.
