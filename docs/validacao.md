# Validação da versão Java

Auditoria ampliada: consulte [Verificação de integridade e funcionamento](verificacao-integridade.md), com 17 testes e a correção de persistência local.

Verificações realizadas em 03/12/2026, com Java 21 e Spring Boot 4.2.0.

## Testes automatizados

`mvnw.cmd test`: **16 testes aprovados, nenhuma falha ou erro**.

Os 14 cenários de API verificam autenticação e logout; proteção das requisições; permissões; CRUD de materiais; entrada por lote; validade e quantidades inválidas; consumo por ordem de validade; aprovação única; indisponibilidade em requisição com vários itens; recusa; isolamento das próprias requisições; administração de usuários; associação/desassociação de setor; histórico, dashboard e auditoria.

Um teste adicional usa transações reais em duas threads para aprovar a mesma requisição simultaneamente: espera uma resposta aceita e um conflito, saldo baixado uma vez e nenhuma movimentação duplicada. O teste de inicialização verifica o carregamento do contexto Spring com H2 de teste.

## Interface e execução real

- TypeScript e build Vite concluídos.
- Servidor Java iniciado com JAR e perfil `avaliacao`; dados SQL de demonstração carregados.
- Login real como administrador, dashboard com quatro materiais e uma requisição inicial.
- Requisição expandida e aprovada pela tela, com comentário e confirmação de sucesso.
- Consulta de estoque confirmou a baixa de 12 para 10 unidades de arroz; consulta de lote confirmou o mesmo saldo.
- Histórico mostrou 80 unidades de entrada inicial, 2 unidades de saída e a referência à requisição aprovada.
- PDF exportado pela interface e primeira página renderizada para inspeção: gráfico, totais, listas e tabela legíveis.
- Consulta de usuários exibiu corretamente os três perfis e seus setores.
- Entrada de material sem validade registrada com sucesso pela tela.
- Nenhum erro de console observado nas telas verificadas.

## Escopo

Os dados utilizados são fictícios e pertencem ao H2 da versão Java. O banco do PI original não foi utilizado ou alterado. Testes de interface foram feitos em navegador de computador; a interface responsiva foi preservada do projeto original. Não houve publicação ou criação de repositório remoto nesta etapa.
