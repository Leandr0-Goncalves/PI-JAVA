# Sequência de criação e desenvolvimento

Leitura do roteiro público do professor realizada em 03/12/2026. O Notion tem uma primeira parte de REST em memória, uma segunda parte com persistência e uma etapa final aplicada ao PI. As provas e os exercícios de outros domínios não foram acrescentados ao sistema de estoque.

## 1. Ambiente e projeto

Conforme [Aula 01 — Instalação](https://glaucotodesco.notion.site/3175d52a81f580af8754ca8843e85414) e [Aula 02 — Criação](https://glaucotodesco.notion.site/3255d52a81f580639d8dcc16df2d489e): JDK, VS Code, Extension Pack for Java e Spring Boot Extension Pack; Spring Initializr → Maven → Java → grupo, artefato, pacote, JAR e dependências.

O projeto foi gerado pelo Spring Initializr oficial. Os nomes foram adaptados ao PI: `br.edu.fatec`, `pi-java`, `br.edu.fatec.pijava`; Java 21 e Spring Boot 4.2.0. As capturas originais usam versões disponíveis à época da aula; foi utilizada uma versão estável aceita pelo Initializr na data da criação. Spring Web e DevTools são as dependências iniciais; JPA, H2 e Validation entram nas etapas posteriores.

## 2. REST inicial

| Ordem do Notion | Conceito | Aplicação neste PI |
|---|---|---|
| [Hello](https://glaucotodesco.notion.site/3255d52a81f580909a23f27730360b6e) | `@RestController`, `@RequestMapping`, `@GetMapping` | `controllers/HelloController.java`, `GET /hello` |
| [Get All Products](https://glaucotodesco.notion.site/3255d52a81f5808187acfc5f70579e5b) | Classe, atributos, getters/setters, lista e JSON | `entities/Material.java`, `GET /api/materials` |
| [Get By Id](https://glaucotodesco.notion.site/32c5d52a81f58074afc1e7a0e4add9b7) | Construtores e `@PathVariable` | `GET /api/materials/{id}`, resposta 404 para ausente |
| [Salvando](https://glaucotodesco.notion.site/33a5d52a81f580fead62e22ddd374c0e) | `@PostMapping`, `@RequestBody` e teste HTTP | `POST /api/materials`, exemplos em `api.http` |
| [Relacionamentos](https://glaucotodesco.notion.site/35d5d52a81f580599c72f6459f9b79e0) | Herança e associação em UML | `BaseEntity`, setor–usuário, material–lote e requisição–item |

A aula começa com `ArrayList`; a versão final utiliza a persistência ensinada na segunda parte do curso. A lista em memória não foi mantida como armazenamento do sistema.

## 3. Banco de dados, na ordem apresentada

| Aula | Implementação verificável |
|---|---|
| [01 — Criação](https://glaucotodesco.notion.site/3b15d52a81f5800a8c97c4cb7792c64f) | `pom.xml`, starters Data JPA e H2 |
| [02 — Entidade](https://glaucotodesco.notion.site/3b15d52a81f5808eb6ebdc30957fcb55) | `entities/*`: `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, encapsulamento |
| [03 — Repositório](https://glaucotodesco.notion.site/3b15d52a81f5802cb3e1ee26b748813e) | `repositories/*Repository.java`, `JpaRepository<Entidade,Long>` |
| [04 — application.properties](https://glaucotodesco.notion.site/3b15d52a81f580fa891ed79f42248506) | Configuração comum e perfis `local`, `avaliacao`, `test` |
| [05 — Seeding](https://glaucotodesco.notion.site/3b15d52a81f58038937ff233591d610b) | `data.sql` e `config/DemoDataInitializer`: dados fictícios somente no banco novo |
| [06 — H2-Console](https://glaucotodesco.notion.site/3b15d52a81f580ff8481fee165d24b6c) | `/h2-console`, tabelas e chaves estrangeiras |
| [07 — Service](https://glaucotodesco.notion.site/3b85d52a81f580fa928ccf26377ae038) | `services/MaterialService`, regras separadas do HTTP |
| [08 — Controller](https://glaucotodesco.notion.site/3b85d52a81f580a289eee0fb6f8a799b) | `controllers/MaterialController`, `ResponseEntity` |
| [10 — CRUD](https://glaucotodesco.notion.site/3bf5d52a81f5807b8f04f4fc6ea29aa5) | GET, GET por ID, POST 201 com Location, PUT/PATCH e DELETE 204 |
| [11 — DTOs](https://glaucotodesco.notion.site/3bf5d52a81f580869119fd53a7ee96ca) | Records em `dtos/Requests` e `dtos/Responses` |
| [12 — Mappers](https://glaucotodesco.notion.site/3bf5d52a81f5801bab00e625fc832648) | `mappers/ApiMapper`, conversão de entidade para DTO e cópia da entrada |
| [13 — Validation](https://glaucotodesco.notion.site/3bf5d52a81f58073905ad3b051014ce7) | `@Valid`, `@NotBlank`, `@Positive`, `@Size`, mensagens HTTP 400 |

## 4. Relacionamentos JPA e projeto final

A [aula de relacionamentos JPA](https://glaucotodesco.notion.site/3fe5d52a81f58098b8a3ee702e13ad96) relaciona regra de negócio, cardinalidade, anotação, chave estrangeira, endpoint e JSON. Consulte [modelagem-jpa.md](modelagem-jpa.md) e siga uma requisição do cadastro do solicitante até a aprovação e a movimentação de estoque.

O [projeto final](https://glaucotodesco.notion.site/3fe5d52a81f581a296b0f262cecf8b7e) pede a evolução do backend do próprio PI e a preservação de domínio, escopo e identidade. Permite integrar as outras tecnologias do PI. Por isso, o backend foi refeito em Java e a interface React foi preservada.

As relações usadas são as necessárias ao estoque. `RequisitionItem` é uma entidade de associação com quantidade: não foi substituída por `@ManyToMany`, pois o vínculo contém dados próprios. Não foram criadas relações artificiais `@OneToOne` apenas para preencher uma lista de anotações.

## 5. Evidências para avaliação

| Exigência | Evidência |
|---|---|
| Spring Boot executável e H2 | `iniciar.cmd -Avaliacao` |
| Controller, Service, Repository | Pacotes separados em `src/main/java` |
| CRUD e HTTP | `MaterialController`, `docs/api.http` |
| DTOs, mappers e validação | `Requests`, `Responses`, `ApiMapper`, `ApiExceptionHandler` |
| Persistência e associação reais | Entidades, repositórios e fluxo de requisição |
| Dados reproduzíveis | `data.sql`, perfil `avaliacao` |
| DER, FKs e explicação de propriedade | `docs/modelagem-jpa.md` |
| Demonstração prática | `docs/demonstracao.md`, testes de integração e interface |
| Participação e domínio individual | Preparação e apresentação a serem feitas pela equipe |

Os arquivos mostram a aplicação final e o percurso de aprendizado. Não representam um histórico de commits simulado das aulas.
