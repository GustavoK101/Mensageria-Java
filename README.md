# API de Gerenciamento de Cursos e Matrículas

**Alunos:**

| Nome | RA |
|------|----|
| Gustavo Kramer | 2554666 |
| Juan Gabriel Benitez Bogo | 02601753 |

**Disciplina:** Integração de Software — UTFPR  
**Trabalho Prático 2:** Desenvolvimento de API REST com Spring Boot

## Descrição

API REST desenvolvida com **Spring Boot** e banco **H2** (em memória) para gerenciar **cursos**, **alunos** e as **matrículas** dos alunos nos cursos.

Recursos utilizados:

- CRUD completo com rotas REST (`GET`, `POST`, `PUT`, `DELETE`)
- Persistência com **Spring Data JPA / Hibernate**
- Relacionamentos `@OneToMany` / `@ManyToOne` (Curso 1–N Matrícula N–1 Aluno)
- **Bean Validation** (`@NotBlank`, `@NotNull`, `@Size`, `@Email`, `@Min`, `@Positive`, `@PastOrPresent`, `@Pattern`) com mensagens de erro em português
- **Paginação e ordenação** com `Pageable` (`page`, `size`, `sort`)
- Tratamento global de erros (`@RestControllerAdvice`) com respostas JSON padronizadas
- Regras de negócio na camada de serviço

### Tecnologias

- Java 17+
- Spring Boot 4.0.9 (Web MVC, Data JPA, Validation, H2 Console)
- H2 Database
- Maven (wrapper incluso — não precisa ter o Maven instalado)

## Estrutura do projeto

```
src/main/java/br/edu/utfpr/cursos
├── CursosApiApplication.java      # Classe principal
├── controller/                    # Camada REST (endpoints)
│   ├── CursoController.java
│   ├── AlunoController.java
│   └── MatriculaController.java
├── service/                       # Regras de negócio
│   ├── CursoService.java
│   ├── AlunoService.java
│   └── MatriculaService.java
├── repository/                    # Acesso a dados (Spring Data JPA)
│   ├── CursoRepository.java
│   ├── AlunoRepository.java
│   └── MatriculaRepository.java
├── model/                         # Entidades JPA
│   ├── Curso.java
│   ├── Aluno.java
│   ├── Matricula.java
│   └── StatusMatricula.java
├── dto/                           # Objetos de requisição
│   ├── MatriculaRequest.java
│   └── AtualizarStatusRequest.java
└── exception/                     # Exceções e tratamento global de erros
src/main/resources
├── application.properties
└── data.sql                       # Dados iniciais para demonstração
```

## Modelagem

| Entidade      | Campos                                                                    |
|---------------|---------------------------------------------------------------------------|
| **Curso**     | `id`, `nome` (obrigatório, mín. 5 caracteres), `cargaHoraria` (> 0), `categoria` (obrigatória), `ativo` (obrigatório) |
| **Aluno**     | `id`, `nome` (obrigatório), `email` (obrigatório, válido e único), `idade` (mín. 16), `telefone` (opcional) |
| **Matrícula** | `id`, `dataMatricula` (obrigatória), `status` (obrigatório), `aluno` (obrigatório), `curso` (obrigatório) |

Status possíveis da matrícula (salvos como texto no banco): `ATIVA`, `TRANCADA`, `CONCLUIDA`, `CANCELADA`.

## Como executar

Pré-requisito: **JDK 17 ou superior** instalado (`java -version`).

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

Ou gerando o `.jar`:

```bash
./mvnw clean package
java -jar target/cursos-api-0.0.1-SNAPSHOT.jar
```

A API sobe em **http://localhost:8080**.

Ao iniciar, o banco já é populado com dados de exemplo (`data.sql`): 5 cursos (o curso 4 é **inativo**), 4 alunos e 4 matrículas.

### Console do H2

- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:cursosdb`
- Usuário: `sa` — Senha: _(vazia)_

### Testes automatizados

```bash
./mvnw test
```

### Requisições de exemplo

O arquivo [`requests.http`](requests.http) tem exemplos de todas as rotas, prontos para usar no VS Code (extensão _REST Client_) ou no IntelliJ.

## Endpoints

### Cursos

| Método   | Rota            | Descrição                    | Sucesso |
|----------|-----------------|------------------------------|---------|
| `POST`   | `/cursos`       | Cadastrar curso              | 201     |
| `GET`    | `/cursos`       | Listar cursos (paginado)     | 200     |
| `GET`    | `/cursos/{id}`  | Buscar curso por ID          | 200     |
| `PUT`    | `/cursos/{id}`  | Atualizar curso              | 200     |
| `DELETE` | `/cursos/{id}`  | Remover curso                | 204     |

```json
POST /cursos
{ "nome": "Java com Spring Boot", "cargaHoraria": 60, "categoria": "Programação", "ativo": true }
```

### Alunos

| Método   | Rota            | Descrição                    | Sucesso |
|----------|-----------------|------------------------------|---------|
| `POST`   | `/alunos`       | Cadastrar aluno              | 201     |
| `GET`    | `/alunos`       | Listar alunos (paginado)     | 200     |
| `GET`    | `/alunos/{id}`  | Buscar aluno por ID          | 200     |
| `PUT`    | `/alunos/{id}`  | Atualizar aluno              | 200     |
| `DELETE` | `/alunos/{id}`  | Remover aluno                | 204     |

```json
POST /alunos
{ "nome": "Ana Souza", "email": "ana@email.com", "idade": 19, "telefone": "(41) 99999-1111" }
```

### Matrículas

| Método   | Rota                | Descrição                                   | Sucesso |
|----------|---------------------|---------------------------------------------|---------|
| `POST`   | `/matriculas`       | Realizar matrícula                          | 201     |
| `GET`    | `/matriculas`       | Listar matrículas (paginado)                | 200     |
| `GET`    | `/matriculas/{id}`  | Buscar matrícula por ID                     | 200     |
| `PUT`    | `/matriculas/{id}`  | Atualizar status da matrícula               | 200     |
| `DELETE` | `/matriculas/{id}`  | Cancelar matrícula (status → `CANCELADA`)   | 204     |

```json
POST /matriculas
{ "alunoId": 1, "cursoId": 3 }
```

`dataMatricula` (formato `yyyy-MM-dd`) e `status` são opcionais no cadastro; por padrão a data é a de hoje e o status é `ATIVA`.

```json
PUT /matriculas/1
{ "status": "CONCLUIDA" }
```

O cancelamento (`DELETE`) não apaga o registro: ele muda o status para `CANCELADA` e mantém o histórico.

### Paginação

Todas as rotas de listagem aceitam `page`, `size` e `sort`:

```
GET /cursos?page=0&size=5&sort=nome,asc
GET /alunos?page=1&size=2&sort=idade,desc
GET /matriculas?sort=dataMatricula,desc
```

Padrão: `page=0`, `size=10`, ordenado por `id` ascendente (máximo de 100 itens por página).

Exemplo de resposta:

```json
{
  "content": [ { "id": 2, "nome": "Banco de Dados Relacional", "cargaHoraria": 40, "categoria": "Banco de Dados", "ativo": true } ],
  "page": { "size": 5, "number": 0, "totalElements": 5, "totalPages": 1 }
}
```

## Regras de negócio

| Regra                                              | Resposta          |
|----------------------------------------------------|-------------------|
| Matrícula em curso inativo                         | `422`             |
| Matrícula de aluno menor de 16 anos                | `422` (e o cadastro de aluno já exige idade ≥ 16 → `400`) |
| Exclusão de curso que possui matrículas            | `409 Conflict`    |
| Exclusão de aluno que possui matrículas            | `409 Conflict`    |
| Aluno já matriculado (ATIVA/TRANCADA) no mesmo curso | `409 Conflict`  |
| E-mail de aluno já cadastrado                      | `409 Conflict`    |
| Alterar status de matrícula cancelada              | `422`             |

## Respostas de erro

Erros de validação (`400`):

```json
{
  "timestamp": "2026-11-05T19:00:47.47",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Erro de validação nos dados enviados",
  "caminho": "/cursos",
  "campos": {
    "nome": "O nome do curso deve ter entre 5 e 120 caracteres",
    "cargaHoraria": "A carga horária deve ser maior que 0"
  }
}
```

Recurso não encontrado (`404`) e regras de negócio (`409`/`422`) seguem o mesmo formato, sem o campo `campos`.
