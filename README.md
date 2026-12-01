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

## Fora do MVP

Edição de necessidade, histórico de doações do doador, campanhas, registro direto de recebimento e PostgreSQL com Docker.

## Limitações conhecidas

- A busca não ignora acentos ("monica" não encontra "Mônica").
- A lista de necessidades não tem paginação.
