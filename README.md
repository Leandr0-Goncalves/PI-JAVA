# Estoque Maria Claro — PI em Java
Integrantes: Enzo Bernardo, Leandro Augusto, Lucas Ruivo e Rui Henrique


Versão do Projeto Integrador do almoxarifado do Instituto Maria Claro com **backend Java 21, Spring Boot 4.2, Spring Data JPA e H2**. A interface React/TypeScript do PI foi preservada para manter login, cores, menus, formulários, tabelas, navegação e exportação PDF próximos do sistema original.

A aplicação segue a sequência de [Técnicas Avançadas de Programação](https://glaucotodesco.notion.site/3175d52a81f5800f813fc63a5199d684), incluindo a parte de banco de dados e os requisitos do projeto final. O detalhamento está em [Roteiro das aulas](docs/roteiro-notion.md).

## Iniciar no Windows

Requisito: **JDK 21 ou superior**. O Maven Wrapper está incluído; não é necessário instalar Maven. Na primeira compilação, é necessária conexão à internet para baixar as dependências oficiais. A interface compilada já acompanha o código, portanto **Node.js e Docker não são necessários para iniciar**.

Abra o CMD na pasta `PI-JAVA` e execute:

```cmd
iniciar.cmd
```

Abra [http://localhost:8080](http://localhost:8080). Mantenha o terminal aberto e use `Ctrl+C` para encerrar. O script procura um JDK instalado e configura `JAVA_HOME` somente no processo atual. Ele recompila o backend antes de iniciar, para aplicar alterações Java.

Para uma apresentação com banco limpo e dados reproduzíveis a cada início:

```cmd
iniciar.cmd -Avaliacao
```

Para escolher outra porta:

```cmd
iniciar.cmd -Port 8081
```

Se preferir os comandos Maven diretamente, configure `JAVA_HOME` para o JDK 21 e execute:

```cmd
mvnw.cmd spring-boot:run
```

## Contas de demonstração

| Perfil | E-mail | Senha local |
|---|---|---|
| Administrador — Leandro | `adm@gmail.com` | `12345678` |
| Administrador de demonstração | `admin@local.test` | `12345678` |
| Responsável pelo almoxarifado | `almoxarifado@local.test` | `12345678` |
| Solicitante | `solicitante@local.test` | `12345678` |

São contas fictícias para desenvolvimento e avaliação, cadastradas por `data.sql` em um banco novo. O servidor está restrito à máquina local (`127.0.0.1`). Novas contas são cadastradas em **Administração → Usuários**. As senhas são armazenadas com PBKDF2-HMAC-SHA256, salt individual e 210 mil iterações.

Os dados iniciais incluem três setores, quatro materiais, lotes, movimentações de entrada e uma requisição pendente. A data de validade dos exemplos é calculada em relação à data de inicialização. O seeding não é repetido quando já existem usuários no banco.

## Funcionalidades

- Login, logout, sessão em cookie HttpOnly, bloqueio temporário de tentativas e permissões por perfil.
- Dashboard com totais, atalhos, alertas de estoque mínimo e movimentações recentes.
- Cadastro, edição e consulta de materiais por medida/conteúdo ou tamanho, validade e estoque mínimo.
- Entrada com lote, validade e observação; união de entradas do mesmo lote/material/validade.
- Consulta de estoque e lotes, incluindo identificação de vencidos.
- Requisições com múltiplos itens, validação de disponibilidade e consulta das próprias solicitações.
- Aprovação integral ou recusa pelo administrador. A aprovação baixa saldos e consome lotes em ordem de validade na mesma transação; revisão repetida é recusada.
- Cadastro e atualização de setores e usuários, associação ao setor, ativação/desativação e troca de senha pelo administrador.
- Histórico com filtros de período, gráficos de entradas/saídas, materiais mais movimentados/requisitados, paginação e exportação PDF pela interface.
- Auditoria das ações e endpoints de busca por ID, atualização e exclusão lógica de material para demonstração do CRUD.

As regras seguem o código atual do PI, inclusive a aprovação somente por `admin`, a requisição de administrador sem setor e o consumo por validade. Não foram criadas etapas de aprovação parcial ou entrega separada que o PI atual não executa. A exclusão de material desativa o cadastro e preserva vínculos e histórico.

## Banco H2

| Perfil | Finalidade | JDBC URL |
|---|---|---|
| `local` (padrão) | Uso local com persistência após reiniciar | `jdbc:h2:file:./data/estoque` |
| `avaliacao` | Apresentação reproduzível; dados reiniciados ao encerrar | `jdbc:h2:mem:avaliacao` |
| `test` | Testes automatizados isolados; sem seeding | `jdbc:h2:mem:testdb` |

O console fica em [http://localhost:8080/h2-console](http://localhost:8080/h2-console). Use a URL JDBC do perfil em execução (as opções adicionais presentes no arquivo de configuração podem ser mantidas), usuário `sa` e senha vazia. O banco de arquivos fica em `data/`, ignorado pelo Git. O perfil de avaliação não altera os dados persistentes do perfil local. O perfil local usa `WRITE_DELAY=0` para gravar cada transação imediatamente, inclusive quando o processo é encerrado de forma abrupta.

Esta versão usa um banco próprio. Os dados e as credenciais do PostgreSQL do PI original não foram importados. Para inspecionar relações, consulte [Modelagem JPA](docs/modelagem-jpa.md).

## Desenvolvimento e compilação

```text
src/main/java/br/edu/fatec/pijava/
  controllers/     Endpoints REST e códigos HTTP
  services/        Regras de negócio e transações
  repositories/    Interfaces JpaRepository e bloqueios
  entities/        Entidades JPA e relacionamentos reais
  dtos/            Records de entrada e saída
  mappers/         Conversões entre entidades e DTOs
  security/        Sessões, permissões e proteção de requisições
  config/          Configuração MVC e seeding
  exceptions/      Respostas de validação e conflito
src/main/resources/
  application*.properties
  data.sql
  static/          Interface compilada servida pelo Java
frontend/          Código-fonte React/TypeScript preservado do PI
docs/              Roteiro, DER, API e demonstração
```

Para alterar a interface, instale Node.js compatível com o Vite do projeto e execute:

```cmd
compilar.cmd
```

Esse comando instala exatamente o `package-lock.json`, verifica TypeScript, gera a interface, atualiza `src/main/resources/static`, executa os testes Java e gera `target/estoque-maria-claro-java.jar`. Depois, execute `iniciar.cmd`. A pasta `static` é gerada; alterações visuais devem ser feitas em `frontend/src`.

Durante o desenvolvimento, é possível executar o Java em um terminal e `npm ci` / `npm run dev` em `frontend` em outro. O Vite encaminha `/api` para a porta Java 8080. Prefira o endereço `localhost` nos dois serviços.

Para executar somente os testes:

```cmd
mvnw.cmd test
```

## Demonstração acadêmica

1. Execute `iniciar.cmd -Avaliacao` e confira `/hello`.
2. Entre como administrador e consulte dashboard, materiais, estoque e lotes.
3. Cadastre material e entrada; confira a mesma associação no H2.
4. Entre como solicitante e envie uma requisição.
5. Como administrador, aprove a requisição e confira saldo, lotes e histórico.
6. Gere um PDF do histórico e demonstre uma validação ou acesso proibido.
7. Mostre as entidades, as chaves estrangeiras e os DTOs correspondentes.

Há exemplos executáveis em [api.http](docs/api.http), a [referência da API](docs/api.md) e um [guia de apresentação](docs/demonstracao.md). O projeto não precisa de publicação para ser demonstrado.

## Equipe

Projeto derivado do PI Estoque Maria Claro. A relação nominal de participantes não estava informada nos arquivos textuais consultados do repositório de origem; deve ser preenchida pela equipe antes da entrega acadêmica. Nenhum nome foi atribuído automaticamente.

## Referências

- [Roteiro do professor](https://glaucotodesco.notion.site/3175d52a81f5800f813fc63a5199d684).
- [Projeto final — Seminário JPA e Projeto Integrador](https://glaucotodesco.notion.site/3fe5d52a81f581a296b0f262cecf8b7e).
- [Spring Initializr](https://start.spring.io/) — estrutura Maven, Java 21, Spring Web, DevTools, Data JPA, H2 e Validation.
- [Spring MVC e validação](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html).
- [Bloqueios no Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/jpa/locking.html).
