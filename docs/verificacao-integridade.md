# Verificação de integridade e funcionamento — PI-JAVA

Data: 03/12/2026. Resultado: aprovado nos cenários descritos abaixo, após corrigir a durabilidade das gravações do H2 no perfil local.

## Integridade

| Verificação | Resultado |
|---|---|
| Estrutura Maven, Java 21 e dependências gerenciadas pelo Spring Boot | Conferida |
| Compilação limpa do backend | Concluída |
| `mvnw.cmd -B -ntp verify` após a correção | BUILD SUCCESS |
| Testes JUnit/Spring/H2 | 17 aprovados; 0 falhas; 0 erros; 0 ignorados |
| `npm run build` em `frontend` | TypeScript e Vite aprovados |
| Comparação por hash entre `frontend/dist` e `src/main/resources/static` | Nenhuma diferença |
| Estrutura ZIP/CRC do JAR e recursos estáticos/driver H2 incluídos | Aprovada |
| Saldos de materiais comparados à soma dos lotes por SQL independente | 0 inconsistências nos dados de teste |
| `git diff --check` | Sem erros |

Os testes automatizados são 14 cenários de API, um cenário de aprovação simultânea, um teste da configuração de durabilidade local e um teste de inicialização do contexto.

## Funcionamento

Foram executadas 17 verificações com o JAR real, requisições HTTP e banco H2 em arquivo próprio para esta auditoria:

1. JAR sem corrupção e com interface e driver H2 incluídos.
2. Login nos três perfis, cookie HttpOnly e rejeição de acesso anônimo.
3. Seeding reproduzível de materiais, setores e usuários.
4. Rotas diretas da interface retornam o HTML correto.
5. Cadastro relacional de setor e usuário com autenticação.
6. Entradas sem validade unificam o lote e somam o saldo.
7. Requisição, permissões, aprovação, baixa e bloqueio de revisão repetida.
8. Isolamento das requisições e acesso por perfil.
9. Falha em um item preserva integralmente a requisição e os demais saldos.
10. Requisições diferentes concorrendo pelo mesmo estoque não produzem saldo negativo.
11. Entradas fracionárias, nulas e JSON incompatível devolvem 400 sem alterar saldos.
12. Proteção de origem rejeita operações externas.
13. Histórico, agregações, paginação sem duplicidade e auditoria.
14. Desativação e troca de senha revogam sessões antigas.
15. Exclusão lógica preserva os vínculos e o histórico.
16. Consulta SQL independente confirma saldo total igual à soma dos lotes.
17. Banco em arquivo mantém dados após reinício e não duplica o seeding.

No teste de concorrência entre requisições diferentes, havia 10 unidades para dois pedidos de 7. Uma aprovação foi aceita e a outra devolveu 409; o saldo final foi 3. No teste de aprovação repetida da mesma requisição, não ocorreu uma segunda baixa.

A conferência no navegador de computador cobriu login, dashboard, consulta de estoque, consulta de lote e histórico. O cadastro desativado continuou aparecendo como inativo após reiniciar o servidor, e o lote consumido mostrou o saldo correto de 3 unidades. Não foram observados erros de console nas telas verificadas.

A função real `createHistoryPdf`, extraída sem alterações do código atual de `HistoryPage.tsx`, também foi executada em Node com dados de teste. Produziu um PDF válido de 8.767 bytes, renderizado e inspecionado visualmente: título, período, totais, gráfico, listas e tabela legíveis. Essa verificação cobre a geração do documento; não confirma um novo arquivo baixado pelo navegador nesta auditoria.

## Problema encontrado e correção

Foi reproduzida a perda da última alteração de um material quando o processo Java foi finalizado imediatamente após a confirmação da API. O registro aparecia inativo antes do encerramento e voltava ativo ao reabrir o banco.

O H2 usa por padrão um atraso de 500 ms entre o commit e a gravação do log, conforme a [documentação de WRITE_DELAY](https://h2database.com/html/commands.html#set_write_delay). O perfil local agora usa `WRITE_DELAY=0` em `application-local.properties`. A mesma auditoria, com encerramento forçado e reabertura do banco, passou após a alteração.

Foi acrescentado `LocalDurabilityTests`, que consulta a configuração efetiva do H2 e exige gravação sem atraso. Isso detecta uma futura regressão na configuração local. A gravação imediata pode reduzir a vazão de escrita em relação ao modo com atraso; foi priorizada a durabilidade dos registros de estoque.

## Limites da verificação

- Os testes usaram dados fictícios em banco isolado; o banco local de uso do projeto não foi usado para operações de teste.
- A inspeção de interface foi feita em navegador de computador. Não foram executados testes em aparelhos móveis ou testes prolongados de carga.
- O Vite emitiu o aviso de arquivo JavaScript principal acima de 500 kB; isso não impediu a compilação ou os fluxos verificados. Dividir o código pode ser uma melhoria posterior de carregamento.
- Nenhum commit ou publicação foi realizado nesta auditoria. O servidor temporário foi encerrado ao finalizar.
