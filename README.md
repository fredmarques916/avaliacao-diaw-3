---

# 🎓 Sistema de Matrículas Universitário — DIAW (PUC Minas)

> [!NOTE]
> Plataforma Full Stack para informatização do processo de matrículas universitárias, com autenticação RBAC (JWT + BCrypt), gestão acadêmica completa pela Secretaria, inscrição e cancelamento de disciplinas por Alunos, consulta de turmas por Professores e notificação auditável ao Sistema de Cobranças.

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        Projeto desenvolvido para o <b>Laboratório 03</b> da disciplina de <b>Desenvolvimento e Integração de Aplicações Web (DIAW)</b> do curso de <b>Engenharia de Software — PUC Minas</b>, sob orientação do <a href="https://github.com/joaopauloaramuni">Prof. Dr. João Paulo Carneiro Aramuni</a>. A aplicação implementa ponta a ponta o fluxo de matrículas universitárias utilizando <b>Java 25 + Spring Boot 4</b> no Back-end, <b>React 19 + Vite 8</b> no Front-end e <b>MongoDB Atlas</b> como banco de dados em nuvem, mantendo alinhamento estrito entre os modelos UML (Casos de Uso, Classes e Arquitetura) e o código-fonte entregue.
      </div>
    </td>
    <td>
      <div>
        <img src="https://joaopauloaramuni.github.io/image/logo_ES_vertical.png" alt="Logo Engenharia de Software PUC Minas" width="120px"/>
      </div>
    </td>
  </tr>
</table>

---

## 🚧 Status do Projeto

![Status](https://img.shields.io/badge/Status-Conclu%C3%ADdo-2ea44f?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-25-007ec6?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Wrapper-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-8-646CFF?style=for-the-badge&logo=vite&logoColor=white)
![MongoDB Atlas](https://img.shields.io/badge/MongoDB-Atlas-47A248?style=for-the-badge&logo=mongodb&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT_%2B_BCrypt-0f172a?style=for-the-badge&logo=jsonwebtokens&logoColor=white)

---

## 📚 Índice

- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
- [Histórias de Usuário](#-histórias-de-usuário)
- [Diagramas UML](#-diagramas-uml)
  - [Diagrama de Casos de Uso](#diagrama-de-casos-de-uso)
  - [Diagrama de Classes](#diagrama-de-classes)
- [Coleções MongoDB e Endpoints REST](#-coleções-mongodb-e-endpoints-rest)
- [Instalação e Execução](#-instalação-e-execução)
  - [Pré-requisitos](#pré-requisitos)
  - [Variáveis de Ambiente](#variáveis-de-ambiente)
  - [Execução Rápida (Script Único)](#execução-rápida-windows--script-único)
  - [Execução Manual](#execução-manual-back-end-e-front-end)
  - [Usuários Iniciais (Seed)](#usuários-iniciais-seed-automático)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Testes e Validação](#-testes-e-validação)
- [Documentações Utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 📝 Sobre o Projeto

Uma universidade precisa informatizar e controlar todo o ciclo de matrículas semestrais de forma confiável e auditável. O **Sistema de Matrículas Universitário** resolve o controle de ofertas de cursos e disciplinas, abertura e encerramento de períodos letivos, validação automática de regras acadêmicas de matrícula e integração com o faturamento de cobranças.

- **Contexto:** Trabalho prático (Laboratório 03) da disciplina de DIAW — Engenharia de Software (PUC Minas).
- **Valor entregue:** Elimina inconsistências manuais no limite de disciplinas por aluno (4 obrigatórias + 2 optativas), garante o teto de 60 alunos por turma, automatiza o cancelamento de turmas com menos de 3 inscritos ao encerrar o período e gera trilha de auditoria de notificações ao Sistema de Cobranças.

---

## ✨ Funcionalidades Principais

- 🔐 **Autenticação Obrigatória e RBAC:** Login via usuário ou e-mail com senhas criptografadas em **BCrypt**, emissão de token **JWT (HS256)** e controle de acesso por perfil (`SECRETARIA`, `ALUNO`, `PROFESSOR`).
- 🏛️ **Módulo da Secretaria:**
  - CRUD completo de **Cursos** (código, nome, créditos e disciplinas vinculadas).
  - CRUD completo de **Disciplinas** (código, nome, curso, professor, semestre, tipo obrigatória/optativa, status, créditos, valor e limite máximo de 60 vagas).
  - CRUD completo de **Professores** e **Alunos**.
  - Geração e gestão do **Currículo do Semestre** com controle de abertura, fechamento temporário e **Encerramento Oficial do Período de Matrículas** (disciplinas com `< 3` alunos passam automaticamente para `CANCELADA`; com `>= 3` permanecem `ATIVA`).
  - **Auditoria de Cobranças** com histórico completo de eventos enviados ao Sistema de Cobranças.
- 🎓 **Módulo do Aluno:**
  - Consulta de disciplinas ofertadas no semestre ativo com ocupação em tempo real (`inscritos / 60`).
  - Realização e cancelamento de matrículas exclusivamente enquanto o período de matrículas estiver aberto.
  - Validação estrita no Back-end (refletida no Front-end) dos limites de **4 disciplinas obrigatórias**, **2 disciplinas optativas** e **60 vagas por turma** (com transição automática para `ENCERRADA` ao lotar).
  - Histórico individual das notificações disparadas ao Sistema de Cobranças.
- 👨‍🏫 **Módulo do Professor:**
  - Visualização das disciplinas lecionadas (com filtro por semestre e indicadores de ocupação).
  - Consulta detalhada da lista de **alunos matriculados** em cada disciplina (RA, nome, e-mail, curso, data e status da matrícula).
- 💳 **Integração com Sistema de Cobranças:** Registro automático de `CobrancaNotificacao` a cada matrícula efetivada, cancelada ou impactada por cancelamento de turma no encerramento do semestre.

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end
- **Framework/Biblioteca:** React 19 (`react`, `react-dom`)
- **Build Tool:** Vite 8 (`@vitejs/plugin-react`)
- **Linguagem:** JavaScript (ES Modules)
- **Gerenciamento de Estado:** React Context API (`AuthContext`)
- **Estilização:** CSS3 modular com Design System institucional responsivo

### 🖥️ Back-end
- **Linguagem/Runtime:** Java 25 (JDK 25)
- **Framework:** Spring Boot 4.2.0 (`spring-boot-starter-webmvc`, `spring-boot-starter-validation`)
- **Build e Dependências:** Apache Maven (com Maven Wrapper `mvnw` / `mvnw.cmd`)
- **Persistência:** Spring Data MongoDB 5 + MongoDB Atlas
- **Segurança:** Spring Security 7 + JWT (HS256 via `javax.crypto.Mac`) + `BCryptPasswordEncoder` + CORS configurado para `http://localhost:5173`
- **Tratamento de Erros:** `@RestControllerAdvice` (`GlobalExceptionHandler`) retornando respostas estruturadas em JSON (`ApiError`)

---

## 🏗 Arquitetura

O sistema segue uma **arquitetura cliente-servidor em camadas** com separação clara entre a SPA React (apresentação) e a API REST Spring Boot (regras de negócio, segurança e persistência NoSQL no MongoDB Atlas):

- **Camada de Apresentação (`frontend/interface`):** SPA React + Vite dividida por contexto de autenticação (`AuthContext`) e módulos por perfil (`SecretariaApp`, `AlunoApp`, `ProfessorApp`), comunicando-se com o Back-end via cliente HTTP centralizado (`services/api.js`) com cabeçalho `Authorization: Bearer <JWT>`.
- **Camada de Segurança (`com.api.security`):** `SecurityConfig` stateless + `JwtAuthenticationFilter` + `JwtService` + `CustomUserDetailsService`, protegendo `/api/secretaria/**`, `/api/aluno/**` e `/api/professor/**`.
- **Camada de Controle (`com.api.controller`):** Controladores REST enxutos e especializados por domínio (`AuthController`, `SecretariaCursoController`, `SecretariaDisciplinaController`, `SecretariaPessoaController`, `SecretariaCurriculoController`, `AlunoController`, `ProfessorController`), usando DTOs (`com.api.dto`) validados por Bean Validation.
- **Camada de Serviço (`com.api.service`):** Concentra todas as regras de negócio (`MatriculaService`, `CurriculoSemestreService`, `CobrancaService`, `DisciplinaService`, `CursoService`, `UsuarioService`, `ProfessorService`, `AuthService`).
- **Camada de Persistência (`com.api.repository` e `com.api.model`):** Repositórios Spring Data MongoDB mapeados diretamente para 6 coleções no **MongoDB Atlas**.
- **Padrões adotados:** *Layered Architecture*, *Repository*, *Service Layer*, *DTO (Java Records)*, *Role-Based Access Control (RBAC)* e tratamento global de exceções (`@RestControllerAdvice`).

### Diagrama de Arquitetura

```mermaid
flowchart TB
    subgraph Client["Camada Cliente — Front-end (React 19 + Vite :5173)"]
        UI_LOGIN["LoginPage & AuthContext (JWT)"]
        UI_SEC["Módulo Secretaria\n(Cursos, Disciplinas, Pessoas, Currículo, Cobranças)"]
        UI_ALU["Módulo Aluno\n(Oferta, Matrículas, Limites 4+2, Cobranças)"]
        UI_PROF["Módulo Professor\n(Turmas e Lista de Alunos)"]
        API_CLIENT["Cliente HTTP (src/services/api.js)"]

        UI_LOGIN --> API_CLIENT
        UI_SEC --> API_CLIENT
        UI_ALU --> API_CLIENT
        UI_PROF --> API_CLIENT
    end

    subgraph Backend["Back-end — API REST (Spring Boot 4 + Java 25 :8080)"]
        SEC_FILTER["Spring Security + CORS + JwtAuthenticationFilter"]
        CTRL["Controllers REST\n(Auth | Secretaria | Aluno | Professor)\n+ GlobalExceptionHandler"]
        SRV["Services de Negócio\n(Matricula, Curriculo, Disciplina, Curso, Usuario, Professor)"]
        COB_SRV["CobrancaService\n(Integração Sistema de Cobranças)"]
        REPO["Spring Data MongoDB Repositories"]
        SEED["DataSeeder (CommandLineRunner)"]

        SEC_FILTER --> CTRL
        CTRL --> SRV
        SRV --> COB_SRV
        SRV --> REPO
        COB_SRV --> REPO
        SEED --> REPO
        SEED --> COB_SRV
    end

    subgraph CloudDB["MongoDB Atlas (Cluster em Nuvem)"]
        DB[("Database: sistema_matriculas\n• usuarios\n• cursos\n• disciplinas\n• curriculos_semestre\n• matriculas\n• notificacoes_cobranca")]
    end

    API_CLIENT -- "HTTP/JSON + Bearer JWT" --> SEC_FILTER
    REPO -- "MongoDB Wire Protocol (TLS / SRV)" --> DB
```

---

## 📖 Histórias de Usuário

### Autenticação e Controle de Acesso (Todos os Perfis)

- **HU-01 — Autenticação no Sistema**
  - **Como** usuário cadastrado (`Secretaria`, `Aluno` ou `Professor`),
  - **Quero** autenticar-me com usuário/e-mail e senha,
  - **Para** acessar de forma segura apenas as funcionalidades permitidas ao meu perfil (RBAC via JWT).
  - **Critérios de Aceite:** Senhas armazenadas com BCrypt; rejeição com HTTP `401` para credenciais inválidas; bloqueio HTTP `403` ao tentar acessar rotas de outro perfil.

### Módulo da Secretaria

- **HU-02 — Gerenciar Cursos**
  - **Como** Secretaria Acadêmica,
  - **Quero** cadastrar, listar, editar e remover cursos informando código, nome, número de créditos e disciplinas vinculadas,
  - **Para** manter atualizada a estrutura acadêmica da universidade.

- **HU-03 — Gerenciar Disciplinas**
  - **Como** Secretaria Acadêmica,
  - **Quero** cadastrar, editar, consultar e remover disciplinas com código, nome, curso, professor responsável, semestre, tipo (`OBRIGATORIA` ou `OPTATIVA`), créditos, valor, capacidade (até 60 alunos) e status (`ABERTA`, `ATIVA`, `CANCELADA`, `ENCERRADA`),
  - **Para** organizar a oferta de turmas de cada semestre.

- **HU-04 — Gerenciar Professores e Alunos**
  - **Como** Secretaria Acadêmica,
  - **Quero** realizar o CRUD completo de professores e alunos com geração segura de credenciais de acesso,
  - **Para** permitir que docentes e estudantes utilizem o portal acadêmico.

- **HU-05 — Gerenciar Currículo do Semestre e Período de Matrículas**
  - **Como** Secretaria Acadêmica,
  - **Quero** gerar o currículo do semestre, definir o semestre ativo e abrir ou fechar o período de matrículas,
  - **Para** controlar quando os alunos podem realizar ou cancelar inscrições.

- **HU-06 — Encerramento Automático do Período de Matrículas**
  - **Como** Secretaria Acadêmica,
  - **Quero** acionar o encerramento oficial do período de matrículas,
  - **Para** que o sistema feche as inscrições e avalie automaticamente todas as disciplinas do semestre: alterando para `CANCELADA` aquelas com **menos de 3 alunos** matriculados e mantendo como `ATIVA` aquelas com **3 ou mais alunos**, atualizando as cobranças dos alunos afetados.

- **HU-07 — Auditar Notificações de Cobrança**
  - **Como** Secretaria Acadêmica,
  - **Quero** visualizar o log completo de notificações enviadas ao Sistema de Cobranças,
  - **Para** auditar os valores e eventos gerados pelas matrículas dos alunos.

### Módulo do Aluno

- **HU-08 — Consultar Disciplinas Disponíveis no Semestre**
  - **Como** Aluno,
  - **Quero** visualizar todas as disciplinas ofertadas no semestre atual, com quantidade de inscritos, vagas restantes, professor, tipo e status,
  - **Para** planejar minha grade curricular semestral.

- **HU-09 — Realizar Matrícula com Validação de Regras Acadêmicas**
  - **Como** Aluno,
  - **Quero** me matricular em disciplinas enquanto o período de matrículas estiver aberto,
  - **Para** confirmar minha inscrição no semestre.
  - **Critérios de Aceite:** Bloqueio se o período estiver fechado/encerrado; máximo de **4 disciplinas obrigatórias** e **2 disciplinas optativas** por semestre; limite máximo de **60 alunos** por disciplina (alterando o status para `ENCERRADA` ao atingir 60 inscritos); disparo automático de notificação ao Sistema de Cobranças.

- **HU-10 — Cancelar Matrícula**
  - **Como** Aluno,
  - **Quero** cancelar uma matrícula ativa enquanto o período de matrículas estiver aberto,
  - **Para** ajustar minha grade curricular antes do encerramento do prazo.
  - **Critérios de Aceite:** Caso a disciplina estivesse `ENCERRADA` por lotação (60 alunos), a vaga liberada retorna seu status para `ABERTA`; nova notificação é registrada no Sistema de Cobranças.

- **HU-11 — Consultar Histórico de Cobranças**
  - **Como** Aluno,
  - **Quero** acompanhar as notificações de cobrança geradas pelas minhas matrículas no semestre,
  - **Para** conferir as disciplinas e o valor total semestral enviado ao financeiro.

### Módulo do Professor

- **HU-12 — Consultar Disciplinas Lecionadas e Alunos Matriculados**
  - **Como** Professor,
  - **Quero** visualizar as disciplinas que leciono no semestre e consultar a lista detalhada de alunos matriculados em cada turma (RA, nome, e-mail, curso, data e status da matrícula),
  - **Para** acompanhar a composição e a ocupação das minhas turmas.

### Ator Externo — Sistema de Cobranças

- **HU-13 — Receber Notificações de Efetivação, Alteração e Cancelamento de Matrículas**
  - **Como** Sistema de Cobranças,
  - **Quero** receber e registrar notificações estruturadas sempre que um aluno efetivar, alterar, cancelar uma matrícula ou tiver uma turma cancelada no encerramento do período,
  - **Para** manter o faturamento acadêmico sincronizado e auditável por aluno e semestre.

---

## 📐 Diagramas UML

### Diagrama de Casos de Uso

```mermaid
flowchart LR
    Secretaria(["Secretaria"])
    Aluno(["Aluno"])
    Professor(["Professor"])
    Cobranca(["Sistema de Cobranças"])

    subgraph Sistema["Sistema de Matrículas Universitário"]
        UC_LOGIN(("UC01 - Autenticar no Sistema"))

        UC_CURSOS(("UC02 - Gerenciar Cursos"))
        UC_DISC(("UC03 - Gerenciar Disciplinas"))
        UC_PESSOAS(("UC04 - Gerenciar Professores e Alunos"))
        UC_CURRICULO(("UC05 - Gerenciar Currículo e Abrir/Fechar Período"))
        UC_ENCERRAR(("UC06 - Encerrar Período de Matrículas\n(Cancelar < 3 / Ativar >= 3)"))
        UC_AUDIT(("UC07 - Auditar Notificações de Cobrança"))

        UC_OFERTA(("UC08 - Visualizar Disciplinas do Semestre"))
        UC_MATRICULAR(("UC09 - Realizar Matrícula\n(Máx 4 Obrig., 2 Opt., 60 Vagas)"))
        UC_CANCELAR(("UC10 - Cancelar Matrícula"))
        UC_MINHAS_COB(("UC11 - Consultar Cobranças do Aluno"))

        UC_TURMAS(("UC12 - Visualizar Disciplinas Lecionadas"))
        UC_LISTA_ALUNOS(("UC13 - Consultar Alunos Matriculados na Turma"))

        UC_NOTIFICAR(("UC14 - Registrar Notificação de Cobrança"))
    end

    Secretaria --> UC_LOGIN
    Secretaria --> UC_CURSOS
    Secretaria --> UC_DISC
    Secretaria --> UC_PESSOAS
    Secretaria --> UC_CURRICULO
    Secretaria --> UC_ENCERRAR
    Secretaria --> UC_AUDIT

    Aluno --> UC_LOGIN
    Aluno --> UC_OFERTA
    Aluno --> UC_MATRICULAR
    Aluno --> UC_CANCELAR
    Aluno --> UC_MINHAS_COB

    Professor --> UC_LOGIN
    Professor --> UC_TURMAS
    Professor --> UC_LISTA_ALUNOS

    UC_MATRICULAR -. "<<include>>" .-> UC_NOTIFICAR
    UC_CANCELAR -. "<<include>>" .-> UC_NOTIFICAR
    UC_ENCERRAR -. "<<extend>>" .-> UC_NOTIFICAR
    UC_LISTA_ALUNOS -. "<<include>>" .-> UC_TURMAS

    UC_NOTIFICAR --> Cobranca
```

### Diagrama de Classes

> [!IMPORTANT]
> **Alinhamento 100% com o código Spring Boot:** Todas as classes, enumerações, atributos, constantes e métodos abaixo refletem fielmente os documentos implementados em `backend/api/src/main/java/com/api/model/`.

```mermaid
classDiagram
    direction TB

    class PerfilUsuario {
        <<enumeration>>
        SECRETARIA
        ALUNO
        PROFESSOR
    }

    class TipoDisciplina {
        <<enumeration>>
        OBRIGATORIA
        OPTATIVA
    }

    class StatusDisciplina {
        <<enumeration>>
        ABERTA
        ATIVA
        CANCELADA
        ENCERRADA
    }

    class StatusMatricula {
        <<enumeration>>
        ATIVA
        CANCELADA
        CANCELADA_TURMA
    }

    class StatusPeriodoMatricula {
        <<enumeration>>
        ABERTO
        FECHADO
        ENCERRADO
    }

    class StatusCobranca {
        <<enumeration>>
        ENVIADA
        ATUALIZADA
        CANCELADA
    }

    class Usuario {
        -String id
        -String nome
        -String username
        -String email
        -String senhaHash
        -PerfilUsuario perfil
        -String registroAcademico
        -String cursoId
        -String departamento
        -String titulacao
        -boolean ativo
        -LocalDateTime criadoEm
        +isSecretaria() boolean
        +isAluno() boolean
        +isProfessor() boolean
    }

    class Curso {
        -String id
        -String codigo
        -String nome
        -int numeroCreditos
        -List~String~ disciplinasIds
        +adicionarDisciplina(String disciplinaId) void
        +removerDisciplina(String disciplinaId) void
    }

    class Disciplina {
        +int LIMITE_MAXIMO_ALUNOS$
        +int MINIMO_ALUNOS_ATIVACAO$
        -String id
        -String codigo
        -String nome
        -String cursoId
        -String professorId
        -String semestre
        -TipoDisciplina tipo
        -StatusDisciplina status
        -int creditos
        -BigDecimal valor
        -int capacidadeMaxima
        +aceitaMatricula(long totalInscritos) boolean
        +atualizarStatusPorLotacao(long totalInscritos, boolean periodoAberto) void
        +avaliarEncerramentoPeriodo(long totalInscritos) StatusDisciplina
    }

    class CurriculoSemestre {
        -String id
        -String semestre
        -String descricao
        -boolean ativo
        -boolean periodoMatriculasAberto
        -StatusPeriodoMatricula statusPeriodo
        -LocalDate dataInicioMatriculas
        -LocalDate dataFimMatriculas
        -LocalDateTime encerradoEm
        -List~String~ disciplinasIds
        +abrirPeriodoMatriculas() void
        +fecharPeriodoMatriculas() void
        +encerrarPeriodoMatriculas() void
        +adicionarDisciplina(String disciplinaId) void
        +removerDisciplina(String disciplinaId) void
    }

    class Matricula {
        +int MAX_OBRIGATORIAS_SEMESTRE$
        +int MAX_OPTATIVAS_SEMESTRE$
        -String id
        -String alunoId
        -String disciplinaId
        -String semestre
        -TipoDisciplina tipoDisciplina
        -StatusMatricula status
        -LocalDateTime dataMatricula
        -LocalDateTime dataCancelamento
        +cancelar() void
        +cancelarPorTurma() void
    }

    class CobrancaNotificacao {
        -String id
        -String alunoId
        -String alunoNome
        -String alunoEmail
        -String semestre
        -String tipoEvento
        -List~ItemCobranca~ disciplinas
        -BigDecimal valorTotal
        -StatusCobranca statusCobranca
        -String mensagem
        -LocalDateTime dataHora
        +recalcularValorTotal() void
    }

    class ItemCobranca {
        -String disciplinaId
        -String codigoDisciplina
        -String nomeDisciplina
        -TipoDisciplina tipo
        -BigDecimal valor
    }

    Usuario --> PerfilUsuario : perfil
    Curso "0..1" <-- "0..*" Usuario : aluno vinculado (cursoId)
    Curso "1" o-- "0..*" Disciplina : oferece (cursoId / disciplinasIds)
    Usuario "1" <-- "0..*" Disciplina : leciona (professorId)
    Disciplina --> TipoDisciplina : tipo
    Disciplina --> StatusDisciplina : status
    CurriculoSemestre "1" o-- "0..*" Disciplina : compõe oferta (disciplinasIds)
    CurriculoSemestre --> StatusPeriodoMatricula : statusPeriodo
    Usuario "1" <-- "0..*" Matricula : aluno (alunoId)
    Disciplina "1" <-- "0..*" Matricula : turma (disciplinaId)
    Matricula --> TipoDisciplina : tipoDisciplina
    Matricula --> StatusMatricula : status
    Usuario "1" <-- "0..*" CobrancaNotificacao : notifica cobrança (alunoId)
    CobrancaNotificacao *-- "0..*" ItemCobranca : disciplinas
    CobrancaNotificacao --> StatusCobranca : statusCobranca
    ItemCobranca --> TipoDisciplina : tipo
```

---

## 🗄️ Coleções MongoDB e Endpoints REST

### Coleções MongoDB

| Coleção | Entidade Java | Campos Principais |
| --- | --- | --- |
| `usuarios` | `Usuario` | `id`, `nome`, `username` (único), `email` (único), `senhaHash`, `perfil`, `registroAcademico`, `cursoId`, `departamento`, `titulacao`, `ativo`, `criadoEm` |
| `cursos` | `Curso` | `id`, `codigo` (único), `nome`, `numeroCreditos`, `disciplinasIds` |
| `disciplinas` | `Disciplina` | `id`, `codigo`, `nome`, `cursoId`, `professorId`, `semestre`, `tipo`, `status`, `creditos`, `valor`, `capacidadeMaxima` (máx. 60) |
| `curriculos_semestre` | `CurriculoSemestre` | `id`, `semestre` (único), `descricao`, `ativo`, `periodoMatriculasAberto`, `statusPeriodo`, `dataInicioMatriculas`, `dataFimMatriculas`, `encerradoEm`, `disciplinasIds` |
| `matriculas` | `Matricula` | `id`, `alunoId`, `disciplinaId`, `semestre`, `tipoDisciplina`, `status`, `dataMatricula`, `dataCancelamento` |
| `notificacoes_cobranca` | `CobrancaNotificacao` | `id`, `alunoId`, `alunoNome`, `alunoEmail`, `semestre`, `tipoEvento`, `disciplinas` (`List<ItemCobranca>`), `valorTotal`, `statusCobranca`, `mensagem`, `dataHora` |

### Principais Endpoints da API REST

| Método | Rota | Perfil | Descrição |
| --- | --- | --- | --- |
| `GET` | `/api/health` | Público | Verificação de disponibilidade da API |
| `POST` | `/api/auth/login` | Público | Autentica usuário/e-mail e senha, retornando JWT |
| `GET` | `/api/auth/me` | Autenticado | Retorna dados do usuário autenticado |
| `GET` | `/api/secretaria/dashboard` | `SECRETARIA` | Indicadores gerais e currículo ativo |
| `GET/POST/PUT/DELETE` | `/api/secretaria/cursos` | `SECRETARIA` | CRUD de cursos |
| `GET/POST/PUT/DELETE` | `/api/secretaria/disciplinas` | `SECRETARIA` | CRUD de disciplinas |
| `GET/POST/PUT/DELETE` | `/api/secretaria/professores` | `SECRETARIA` | CRUD de professores |
| `GET/POST/PUT/DELETE` | `/api/secretaria/alunos` | `SECRETARIA` | CRUD de alunos |
| `GET/POST/PUT/DELETE` | `/api/secretaria/curriculos` | `SECRETARIA` | CRUD de currículos do semestre |
| `POST` | `/api/secretaria/curriculos/{id}/abrir-periodo` | `SECRETARIA` | Abre o período de matrículas |
| `POST` | `/api/secretaria/curriculos/{id}/fechar-periodo` | `SECRETARIA` | Fecha temporariamente o período |
| `POST` | `/api/secretaria/curriculos/{id}/encerrar-periodo` | `SECRETARIA` | Encerra período (`< 3` `CANCELADA`, `>= 3` `ATIVA`) |
| `GET` | `/api/secretaria/cobrancas` | `SECRETARIA` | Auditoria de notificações ao Sistema de Cobranças |
| `GET` | `/api/aluno/resumo` | `ALUNO` | Resumo semestral, limites (4 obrig. / 2 opt.) e matrículas |
| `GET` | `/api/aluno/disciplinas` | `ALUNO` | Oferta de disciplinas do semestre ativo |
| `POST` | `/api/aluno/matriculas` | `ALUNO` | Realiza matrícula com validações e notifica cobrança |
| `DELETE` | `/api/aluno/matriculas/{id}` | `ALUNO` | Cancela matrícula (se período aberto) e notifica cobrança |
| `GET` | `/api/aluno/cobrancas` | `ALUNO` | Histórico de cobranças do aluno logado |
| `GET` | `/api/professor/disciplinas` | `PROFESSOR` | Lista disciplinas lecionadas pelo professor |
| `GET` | `/api/professor/disciplinas/{id}/alunos` | `PROFESSOR` | Lista alunos matriculados na disciplina |

---

## 🔧 Instalação e Execução

### Pré-requisitos

- **Java JDK 25** (para o Back-end Spring Boot)
- **Node.js 20+** e **npm** (para o Front-end React + Vite)
- **Cluster MongoDB Atlas** configurado com IP liberado em *Network Access*

### Variáveis de Ambiente

> [!CAUTION]
> **Segurança:** Nenhuma credencial real é versionada no repositório. O arquivo `backend/api/.env` está protegido no `.gitignore` e é carregado automaticamente pelo Spring Boot via `spring.config.import=optional:file:.env[.properties]`.

#### 1. Back-end (`backend/api/.env`)

Copie `backend/api/.env.example` para `backend/api/.env` e preencha os valores reais:

| Variável | Descrição | Exemplo / Placeholder |
| --- | --- | --- |
| `MONGODB_URI` | Connection String do MongoDB Atlas | `mongodb+srv://<usuario>:<senha>@<cluster>.mongodb.net/<database>?retryWrites=true&w=majority` |
| `JWT_SECRET` | Chave secreta HMAC-SHA256 (mín. 32 chars) | `alterar-para-uma-chave-secreta-forte-com-pelo-menos-32-caracteres` |
| `JWT_EXPIRATION_MS` | Expiração do token JWT em ms | `86400000` (24 horas) |
| `SERVER_PORT` | Porta HTTP da API | `8080` |
| `CORS_ALLOWED_ORIGINS` | Origens permitidas no CORS | `http://localhost:5173` |

#### 2. Front-end (`frontend/interface/.env` — opcional)

| Variável | Descrição | Padrão |
| --- | --- | --- |
| `VITE_API_URL` | URL base da API Spring Boot | `http://localhost:8080/api` |

### Execução Rápida (Windows — Script Único)

Na raiz do repositório (`avaliacao-diaw-3`), execute o script que instala dependências pendentes, inicia o Back-end (`8080`), inicia o Front-end (`5173`), aguarda `/api/health` responder `UP` e abre automaticamente o navegador:

```powershell
.\start.ps1
```

*(Ou clique duas vezes em `start.bat` no Windows Explorer.)*

### Execução Manual (Back-end e Front-end)

**Terminal 1 — Back-end (Spring Boot):**
```powershell
cd backend/api
.\mvnw.cmd spring-boot:run
```

**Terminal 2 — Front-end (React + Vite):**
```powershell
cd frontend/interface
npm install
npm run dev
```

- **Interface Web:** `http://localhost:5173`
- **API REST:** `http://localhost:8080/api`

### Usuários Iniciais (Seed Automático)

Ao iniciar com a coleção `usuarios` vazia, o `DataSeeder` (`CommandLineRunner`) cria automaticamente cursos, disciplinas, currículo do semestre `2026/2`, matrículas iniciais e os usuários abaixo (com senhas criptografadas via BCrypt):

| Perfil | Usuário (`username`) | E-mail | Senha |
| --- | --- | --- | --- |
| `SECRETARIA` | `secretaria` | `secretaria@pucminas.edu.br` | `secretaria123` |
| `PROFESSOR` | `prof.claudia` | `claudia@pucminas.edu.br` | `professor123` |
| `PROFESSOR` | `prof.marcos` | `marcos@pucminas.edu.br` | `professor123` |
| `ALUNO` | `aluno.lucas` | `lucas@pucminas.edu.br` | `aluno123` |
| `ALUNO` | `aluno.mariana` | `mariana@pucminas.edu.br` | `aluno123` |
| `ALUNO` | `aluno.rafael` | `rafael@pucminas.edu.br` | `aluno123` |
| `ALUNO` | `aluno.beatriz` | `beatriz@pucminas.edu.br` | `aluno123` |

---

## 📂 Estrutura de Pastas

```text
avaliacao-diaw-3/
├── README.md                 # Documentação oficial, Histórias de Usuário e Diagramas UML
├── .gitignore                # Proteção de .env, credenciais locais e diretórios de build
├── start.ps1                 # Script PowerShell para subir Back-end + Front-end
├── start.bat                 # Atalho executável para o start.ps1 no Windows
├── backend/
│   └── api/                  # API REST Spring Boot 4 (Java 25 + Maven Wrapper)
│       ├── .env.example      # Modelo de variáveis de ambiente (sem credenciais reais)
│       ├── pom.xml
│       └── src/main/java/com/api/
│           ├── config/       # DataSeeder (seed inicial)
│           ├── controller/   # AuthController, Secretaria*Controllers, AlunoController, ProfessorController
│           ├── dto/          # Contratos de entrada/saída (Records + Bean Validation)
│           ├── exception/    # GlobalExceptionHandler (@RestControllerAdvice) e exceções de domínio
│           ├── model/        # Documentos MongoDB e enums de domínio
│           ├── repository/   # Interfaces MongoRepository
│           ├── security/     # SecurityConfig, JwtService, JwtAuthenticationFilter, CustomUserDetailsService
│           └── service/      # Regras de negócio e CobrancaService
└── frontend/
    └── interface/            # SPA React 19 + Vite 8
        ├── .env.example
        └── src/
            ├── components/   # LoginPage, Layout, StatusBadge
            ├── context/      # AuthContext (sessão JWT e perfil logado)
            ├── pages/
            │   ├── secretaria/ # SecretariaApp, CursosTab, DisciplinasTab, PessoasTab, CurriculosTab
            │   ├── aluno/      # AlunoApp
            │   └── professor/  # ProfessorApp
            └── services/     # api.js (cliente HTTP centralizado)
```

---

## 🧪 Testes e Validação

### Compilação do Back-end (Maven + Java 25)
```powershell
cd backend/api
.\mvnw.cmd clean compile test-compile
```

### Build de Produção do Front-end (Vite)
```powershell
cd frontend/interface
npm run build
```

### Checklist de Validação Funcional
- Login com os 3 perfis (`SECRETARIA`, `ALUNO`, `PROFESSOR`) e rejeição de credenciais inválidas (`401`) / acesso cross-role (`403`).
- Bloqueio automático ao tentar matricular na 5ª disciplina obrigatória ou na 3ª disciplina optativa.
- Bloqueio ao tentar matricular ou cancelar com período de matrículas fechado.
- Transição automática para `ENCERRADA` ao atingir 60 inscritos em uma disciplina.
- Encerramento oficial do período pela Secretaria marcando disciplinas `< 3` como `CANCELADA` e `>= 3` como `ATIVA`.
- Geração e exibição de notificações em `notificacoes_cobranca` na Auditoria da Secretaria e no histórico do Aluno.

---

## 🔗 Documentações Utilizadas

- 📖 **Spring Boot:** [Documentação Oficial do Spring Boot](https://docs.spring.io/spring-boot/index.html)
- 📖 **Spring Data MongoDB:** [Referência Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
- 📖 **Spring Security:** [Documentação Spring Security](https://docs.spring.io/spring-security/reference/)
- 📖 **MongoDB Atlas:** [Documentação MongoDB Atlas](https://www.mongodb.com/docs/atlas/)
- 📖 **React:** [Documentação Oficial do React](https://react.dev/reference/react)
- 📖 **Vite:** [Guia de Configuração do Vite](https://vite.dev/config/)
- 📖 **Template de README:** [Repositório da Disciplina — Prof. Dr. João Paulo Aramuni](https://github.com/joaopauloaramuni/desenvolvimento-e-integracao-de-aplicacoes-web/blob/main/TEMPLATES/template_README.md)

---

## 👥 Autores

| 👤 Nome | :octocat: GitHub | 🎓 Curso |
| --- | --- | --- |
| **Frederico Marcos de Paula Marques** | [@fredmarques916](https://github.com/fredmarques916) | Engenharia de Software — PUC Minas |

---

## 🙏 Agradecimentos

- [**Engenharia de Software — PUC Minas**](https://www.pucminas.br/) — Pela estrutura acadêmica e fomento às boas práticas de Engenharia de Software.
- [**Prof. Dr. João Paulo Carneiro Aramuni**](https://github.com/joaopauloaramuni) — Pela orientação na disciplina de Desenvolvimento e Integração de Aplicações Web (DIAW), modelagem UML e padronização de documentação.

---

## 📄 Licença

Este projeto foi desenvolvido para fins acadêmicos na disciplina de DIAW (PUC Minas) e está distribuído sob a licença **MIT**.
