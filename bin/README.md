# EventIF - Sistema de Gestão de Eventos Acadêmicos

Trabalho final de **Tópicos em Java para a Web** (IFCE - Campus Fortaleza, prof. Corneli Gomes Furtado Júnior).

O EventIF divulga eventos acadêmicos, recebe inscrições em atividades, controla presença e emite certificado.

## Integrantes

- Juan Lucas Bezerra Insaurralde
- (colocar o segundo integrante aqui, se houver)

## Vídeo

**Link:** (colar aqui o link do YouTube não listado ou do Google Drive)

## Tecnologias

Java 21 · Spring Boot 3.3 · Spring MVC + Thymeleaf · Spring Data JPA/Hibernate · Spring Security 6 · PostgreSQL 16 · Maven · Docker

## Pré-requisitos

**Com Docker (recomendado):** Docker com Compose v2. Não precisa instalar Java nem Maven.

**Sem Docker:** JDK 21, Maven 3.9+ e PostgreSQL 14+.

## Como subir com Docker

```bash
git clone <url-do-repositorio>
cd eventif
docker compose up --build
```

Na primeira vez demora alguns minutos (baixa dependências e compila). Quando aparecer `Started EventIfApplication`, abra:

**http://localhost:8080**

Para parar: `Ctrl+C` e depois `docker compose down` (use `docker compose down -v` para apagar o banco também).

## Como subir sem Docker

1. Criar o banco no PostgreSQL:

```sql
CREATE USER eventif WITH PASSWORD 'eventif';
CREATE DATABASE eventif OWNER eventif;
```

2. Rodar:

```bash
mvn spring-boot:run
```

3. Acessar **http://localhost:8080**

## Variáveis de ambiente

Todas têm valor padrão. Só precisa mudar se o seu banco for diferente.

| Variável | Padrão |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/eventif` |
| `DB_USER` | `eventif` |
| `DB_PASSWORD` | `eventif` |

As tabelas são criadas sozinhas pelo Hibernate. O tamanho da página da tela inicial é `app.pagina.tamanho` no `application.properties` (está em 2 de propósito, pra paginação aparecer na demonstração).

## Usuários de teste

Criados automaticamente na subida da aplicação.

| Perfil | Email | Senha |
|---|---|---|
| Administrador | `admin@eventif.com` | `admin123` |
| Organizador | `organizador@eventif.com` | `organizador123` |
| Participante | `participante@eventif.com` | `participante123` |

Contas criadas pelo cadastro público sempre nascem como participante. O admin pode conceder o perfil de organizador na tela **Administração**.

## Dados de exemplo

- 2 categorias: *Tecnologia* e *Cultura e Extensão*
- 2 eventos publicados do organizador demo, com atividades: *Semana da Computação* e *Jornada de Extensão*
- A oficina de Git tem só 2 vagas (para testar vagas esgotadas)
- O participante demo já começa inscrito na palestra da *Jornada de Extensão*

Para testar o certificado: o organizador registra a presença do participante nessa palestra e encerra a *Jornada de Extensão*. Depois o participante abre **Minhas inscrições** e clica em *Certificado*.

## Estrutura do projeto

```
src/main/java/br/edu/ifce/eventif
├── model        entidades JPA (Usuario, Perfil, Categoria, Evento, Atividade, Inscricao) e enums
├── repository   Spring Data JPA (consultas derivadas e paginadas)
├── service      regras de negócio (RN01 a RN07)
├── controller   Publico, Participante, Organizador, Admin (+ RegrasAdvice, que mostra os erros de regra)
├── dto          formulários com Bean Validation e o Certificado
├── config       SecurityConfig, UsuarioDetailsService e DataLoader (dados de exemplo)
└── exception    RegraNegocioException
src/main/resources/templates   Thymeleaf (layout único em fragments/layout.html)
```

## Segurança

- `SecurityFilterChain` com login próprio em `/login`, senhas com `BCryptPasswordEncoder` e `UserDetailsService` que busca o usuário pelo email.
- Rotas públicas: `/`, `/eventos/**`, `/cadastro`, `/login`. `/organizador/**` só ORGANIZADOR, `/admin/**` só ADMIN, `/inscricoes/**` e `/certificados/**` só PARTICIPANTE (conforme a matriz de acesso). O resto exige login.
- O organizador só altera os próprios eventos: o service confere o dono e lança `AccessDeniedException`, o que resulta em **403** ao trocar o id na URL.
- O participante só vê e cancela as próprias inscrições: o usuário vem sempre da sessão (`Principal`), nunca do formulário.
- Os menus usam `sec:authorize`, mas a proteção de verdade é feita no servidor.

## Requisitos atendidos

RF01 a RF14, RN01 a RN07, RS01 a RS07, RI01 a RI03 e RT01 a RT05.

## Extras

Nenhum extra foi implementado (EX01 a EX04). O certificado é uma página HTML própria para impressão (dá para salvar como PDF pelo navegador).
