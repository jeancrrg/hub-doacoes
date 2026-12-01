# Hub de Doações

Aplicação web que conecta doadores às necessidades atuais de instituições de Uberlândia/MG. A instituição publica o que precisa, o doador consulta e registra a doação, a entrega acontece diretamente entre as partes e a instituição confirma o recebimento, atualizando as quantidades.

Este repositório contém o **MVP**: apenas os requisitos "Essenciais" da especificação.

## Tecnologias

- Java 21, Spring Boot 3.5 (Web, Data JPA, Validation, Security + JWT)
- MapStruct 1.6 (todas as conversões entre request, entidade e response)
- H2 em arquivo (persistente) com migrações Flyway
- Front-end estático em HTML, CSS e JavaScript puros, servido pela própria aplicação

## Como executar

Pré-requisitos: JDK 21 ou superior e Maven 3.9+.

```
mvn spring-boot:run
```

A aplicação sobe em `http://localhost:8080`. Os dados ficam em `./data` e permanecem após reiniciar.

Variável de ambiente opcional (obrigatória fora do desenvolvimento):

| Variável | Descrição |
|---|---|
| `JWT_SECRET` | Segredo de assinatura dos tokens, com no mínimo 32 caracteres. Há um valor de desenvolvimento no `application.yml`. |

Testes automatizados: `mvn test`.

Na primeira execução a aplicação já carrega dados de demonstração (migração `db/seed/V7__dados_demonstracao.sql`): 3 instituições e 10 necessidades, para o doador ver opções logo após se cadastrar. Os testes automatizados não carregam esses dados. As instituições de demonstração têm senha `senha12345`:

| Instituição | E-mail |
|---|---|
| Instituto Caminhos (Santa Mônica) | `instituto.caminhos@hubdoacoes.com` |
| Associação Abraço Local (Martins) | `abraco.local@hubdoacoes.com` |
| Casa Novos Laços (Planalto) | `novos.lacos@hubdoacoes.com` |

Há também 3 doadores de demonstração, com a mesma senha: `mariana.souza@hubdoacoes.com`, `bom.preco@hubdoacoes.com` e `grupo.solidario@hubdoacoes.com`. As quantidades já recebidas (arroz 45, cobertores 32, sabonetes 70) têm doações confirmadas no histórico, e as necessidades "Feijão" (Instituto Caminhos) e "Pasta de dente" (Casa Novos Laços) têm uma doação pendente cada, para testar "Confirmar recebimento".

Para usar: cadastre uma instituição e um doador em "Cadastrar-se", entre com cada um e percorra o fluxo (publicar necessidade, doar, confirmar recebimento).

## Arquitetura

Monólito modular. Cada módulo segue MVC com a estrutura de pastas abaixo.

```
<modulo>/
├── controller/            endpoints REST
├── domain/
│   ├── dto/request/       objetos de entrada
│   ├── dto/response/      objetos de saída
│   ├── entity/            entidades, enums e value objects
│   └── mapper/            interfaces MapStruct
├── repository/            interfaces Spring Data
└── service/               regras de aplicação
```

| Módulo | Responsabilidade |
|---|---|
| `cadastro` | Doador, instituição, login e perfis |
| `necessidade` | Necessidades e doações (a `Doacao` pertence ao agregado `Necessidade`) |
| `campanha` | Congelado no MVP (rotas bloqueadas) |
| `shared` | Tratamento de erros e segurança |

Um módulo só usa outro por interface pública na raiz do módulo (`CadastroConsulta`, `NecessidadeConsulta`). Essa regra é verificada por testes de arquitetura (ArchUnit).

Nomes de repositório da especificação: `IDoadorRepository` corresponde a `DoadorRepository`, `IInstituicaoReceptoraRepository` a `InstituicaoRepository`, `INecessidadeRepository` a `NecessidadeRepository`. A `Doacao` é acessada pelo agregado `Necessidade`.

O front fica em `src/main/resources/static`, no mesmo layout do protótipo, organizado por módulo em `js/modules/<modulo>/` (model, view e controller).

## Principais endpoints

| Método e rota | Acesso | Função |
|---|---|---|
| `POST /api/doadores` | público | Cadastrar doador |
| `POST /api/instituicoes` | público | Cadastrar instituição |
| `POST /api/auth/login` | público | Entrar (devolve o token) |
| `GET /api/necessidades?busca=&categoria=` | público | Consultar necessidades disponíveis |
| `GET /api/necessidades/{codigo}` | público | Detalhe com orientações de entrega |
| `POST /api/necessidades` | instituição | Cadastrar necessidade |
| `POST /api/necessidades/{codigo}/encerrar` | instituição dona | Encerrar necessidade |
| `GET /api/instituicoes/me/necessidades` | instituição | Acompanhar as próprias necessidades |
| `POST /api/necessidades/{codigo}/doacoes` | doador | Registrar doação (fica pendente) |
| `POST /api/necessidades/{codigo}/doacoes/{id}/confirmar` | instituição dona | Confirmar recebimento |
| `GET /api/necessidades/{codigo}/doacoes` | instituição dona | Histórico de doações da necessidade |

Rotas privadas exigem o cabeçalho `Authorization: Bearer <token>`. Erros seguem o formato `{status, mensagem, erros:[{campo, mensagem}]}`.

## Regras de negócio principais

- Status da necessidade: `ABERTA`, `PARCIALMENTE_ATENDIDA`, `ATENDIDA`, `ENCERRADA`. Só as duas primeiras aparecem para doadores e recebem doações.
- A doação nasce `PENDENTE`; a quantidade atendida só aumenta quando a instituição confirma o recebimento.
- Se a soma confirmada passa da meta, a quantidade atendida guarda a soma real e a quantidade restante fica em zero.
- A instituição só gerencia as próprias necessidades e recebimentos.
- Senhas são guardadas com BCrypt; dados de contato do doador nunca são expostos.


## Design patterns utilizados

Todos os padrões abaixo existem no código. Os caminhos são relativos a `src/main/java/com/hubdoacoes/` (back-end) e `src/main/resources/static/js/` (front-end).

### Arquitetura e organização

| Padrão | Onde | Por quê |
|---|---|---|
| **MVC (por módulo)** | Back-end: `<modulo>/controller` (Controller), `<modulo>/domain` com entidades, repositórios e services (Model) e `domain/dto/response` (View em JSON). Front-end: `modules/<modulo>/controller.js`, `model.js` e `view.js` | Separa quem recebe a entrada, quem aplica as regras e quem formata a saída. Cada módulo é revisável e testável sozinho, e a regra de negócio nunca depende da camada web |
| **Service Layer** | `cadastro/service/*Service`, `necessidade/service/NecessidadeService`, `DoacaoService` | Concentra os casos de uso e a transação em um só lugar; os controllers ficam finos e só traduzem HTTP |
| **Facade entre módulos** | `cadastro/CadastroConsulta` (implementada em `cadastro/service/CadastroConsultaImpl`) e `necessidade/NecessidadeConsulta` (`necessidade/service/NecessidadeConsultaImpl`) | Um módulo expõe aos outros uma interface pequena e estável e esconde entidades e repositórios. Por isso `necessidade` consegue os dados públicos de uma instituição sem acessar as classes internas de `cadastro`. O ArchUnit (`ArquiteturaTest`) garante essa fronteira |
| **Repository** | `*/repository/*Repository` (interfaces Spring Data) | Isola o acesso a dados; as regras de negócio não conhecem SQL, e a troca do H2 por PostgreSQL não afeta os services |
| **Dependency Injection (IoC)** | Injeção por construtor em todos os controllers, services e mappers | Dependências explícitas, objetos imutáveis e facilidade de trocar implementações nos testes |

### Modelagem de domínio (DDD tático)

| Padrão | Onde | Por quê |
|---|---|---|
| **Aggregate e Aggregate Root** | `necessidade/domain/entity/Necessidade` é a raiz e contém as `Doacao` | Todas as mudanças de quantidade e status passam pela raiz (`registrarDoacao`, `confirmarDoacao`, `encerrar`), o que garante as regras RN07, RN08 e RN13 e que o restante nunca fique negativo |
| **Rich Domain Model (Tell, Don't Ask)** | `Necessidade`, `Doacao` | Os services mandam a entidade agir (`necessidade.confirmarDoacao(...)`) em vez de alterar campos de fora, então a regra existe em um só lugar |
| **Value Object** | `cadastro/domain/entity/Endereco` (embutido na instituição), records de resposta e de consulta (`InstituicaoPublica`) | Objetos sem identidade própria e imutáveis, definidos pelos valores |
| **Static Factory Method** | `shared/security/UsuarioAutenticado.de(Jwt)`, `shared/exception/ApiErrorResponse.of(...)` | Nomes que dizem a intenção e que escondem como o objeto é montado a partir do token ou do erro |

### Objetos de transferência e conversão

| Padrão | Onde | Por quê |
|---|---|---|
| **DTO** | `*/domain/dto/request` e `*/domain/dto/response` | A API nunca expõe entidades: evita vazar `senhaHash` ou contatos do doador (RNF05) e permite um response por público (pública, detalhe, da instituição) |
| **Mapper (MapStruct)** | `*/domain/mapper/*Mapper` (interfaces `@Mapper(componentModel = "spring")`) | Toda conversão entre request, entidade e response é gerada em compilação, sem código repetitivo e sem erro de cópia de campo |
| **Result / Parameter Object** | `necessidade/service/NecessidadeComInstituicao`, `MinhasNecessidades`, `DoacaoComNomeDoador` | Agrupam dados vindos de módulos diferentes em um valor tipado, que o mapper converte no response |

### Comportamento, segurança e concorrência

| Padrão | Onde | Por quê |
|---|---|---|
| **Chain of Responsibility** | `shared/security/SecurityConfig` (`SecurityFilterChain`) | Cada requisição passa por filtros em sequência (JWT, autorização por perfil e por rota) e só chega ao controller se todos permitirem |
| **Strategy** | `PasswordEncoder` injetado em `cadastro/service/DoadorService`, `InstituicaoService` e `AuthService`; implementação `BCryptPasswordEncoder` definida em `SecurityConfig` | O service depende da interface, não do algoritmo de hash; trocar BCrypt por outro algoritmo é mudar um bean (RNF07) |
| **Centralized Exception Handling (Controller Advice)** | `shared/exception/GlobalExceptionHandler` com `RegraDeNegocioException`, `AcessoNegadoException`, `RecursoNaoEncontradoException` e `CredenciaisInvalidasException` | O domínio lança exceções de negócio sem saber de HTTP, e um ponto único as traduz em 409, 403, 404 e 401 no formato `{status, mensagem, erros}` (RNF08) |
| **Pessimistic Locking** | `necessidade/repository/NecessidadeRepository.buscarParaAtualizar` (`@Lock(PESSIMISTIC_WRITE)`), usado em `DoacaoService.registrar` e `confirmar` e em `NecessidadeService.encerrar` | Serializa as alterações de uma mesma necessidade, para confirmações simultâneas não perderem incremento (RNF06) |
| **Singleton** | Todos os beans Spring (`@Service`, `@Component`, `@RestController`) | Uma única instância sem estado compartilhada pela aplicação, gerenciada pelo contêiner |

### Front-end

| Padrão | Onde | Por quê |
|---|---|---|
| **Front Controller e Registry** | `shared/roteador.js` (`registrarTela`, `go`) | Um único ponto decide qual tela mostrar, aplica a regra de perfil (`EXIGE_PERFIL`) e cada módulo registra suas telas sem o roteador conhecê-las |
| **Observer** | `shared/roteador.js` (`aoNavegar`) com `shared/menu.js` | O menu se atualiza sozinho a cada navegação, sem acoplamento com as telas |
| **Module** | Módulos ES nativos em `modules/<modulo>/` e `shared/` | Escopo isolado por arquivo, dependências explícitas por `import` e nenhuma variável global |
| **Proxy de acesso (gateway de API)** | `shared/api.js` | Centraliza `fetch`, token JWT e conversão de erros em `ApiError` com mapa por campo, em vez de repetir isso em cada tela |
## Perfis e produção

| Perfil | Como ativar | O que muda |
|---|---|---|
| `demo` (padrão quando nenhum perfil é informado) | nada a fazer | Carrega os dados de demonstração (`db/seed`) e usa o segredo JWT de desenvolvimento |
| `prod` | `SPRING_PROFILES_ACTIVE=prod` | **Não** carrega dados de demonstração e **exige** `JWT_SECRET`: sem a variável a aplicação não sobe |
| `test` | usado pelos testes | Banco em memória e sem dados de demonstração |

Variáveis de ambiente (todas opcionais, exceto `JWT_SECRET` em `prod`):

| Variável | Padrão | Descrição |
|---|---|---|
| `JWT_SECRET` | valor de desenvolvimento | Segredo de assinatura dos tokens (mínimo de 32 caracteres) |
| `DB_URL` | `jdbc:h2:file:./data/hubdoacoes` | URL JDBC do banco |
| `DB_USER`, `DB_PASSWORD` | `sa`, vazio | Credenciais do banco |
| `PORT` | `8080` | Porta HTTP |

Para gerar o pacote e executar em produção:

```
mvn clean package
JWT_SECRET=<segredo com 32+ caracteres> SPRING_PROFILES_ACTIVE=prod java -jar target/hub-doacoes-0.1.0.jar
```

Se o banco já foi usado no perfil `demo`, as contas de demonstração (senha `senha12345`) continuam nele. Em produção use um banco novo (outro `DB_URL`) ou remova esses registros.

Antes de expor na internet: publique atrás de um proxy com HTTPS (a aplicação já respeita `X-Forwarded-*`), configure backup do arquivo do banco e veja a seção "Limitações conhecidas".

## Fora do MVP

Edição de necessidade, histórico de doações do doador, campanhas, registro direto de recebimento e PostgreSQL com Docker.

## Limitações conhecidas

- A busca não ignora acentos ("monica" não encontra "Mônica").
- A lista de necessidades não tem paginação.
- O banco é H2 em arquivo (um único nó, sem alta disponibilidade); para escala ou mais de uma instância, migrar para PostgreSQL.
- Não há limite de tentativas de login nem recuperação de senha.
- O token JWT fica no `sessionStorage` do navegador e dura 8 horas; não existe encerramento de sessão no servidor.
- Não há tela de política de privacidade nem consentimento (LGPD).
- Não há endpoint de saúde (`/actuator`) nem pipeline de integração contínua.
