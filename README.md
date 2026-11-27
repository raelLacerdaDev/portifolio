# Portfólio Dinâmico

Monorepo de estudo em Kotlin. Cada recurso começa com contratos e comentários `// TODO` para implementar as camadas passo a passo.

## Organização

| Diretório | Responsabilidade |
| --- | --- |
| `backend/` | API Spring MVC. Cada controller recebe um serviço, cuja implementação recebe um repositório JPA. Requests, responses e entidades têm pacotes próprios. |
| `composeApp/src/commonMain/` | Domínio Kotlin puro, DTOs de rede serializáveis, contratos de repositório, cliente Ktor e esqueletos Compose. |
| `composeApp/src/desktopMain/` | Ponto de entrada JVM que abre uma janela vazia. |
| `composeApp/src/androidMain/` | Biblioteca Android com permissão de internet. Uma Activity hospedeira poderá chamar `App()`. |
| `composeApp/src/iosMain/` | Framework estático com `MainViewController()` para integração futura com um app Xcode. |
| `gradle/libs.versions.toml` | Catálogo compartilhado de plugins e dependências. |

<details>
<summary>Árvore completa dos arquivos do projeto</summary>

```text
monorepo/
├── backend/
│   ├── src/test/kotlin/dev/portfolio/backend/
│   │   ├── controller/
│   │   │   ├── PortfolioApiIntegrationTest.kt
│   │   │   └── PortfolioControllersTest.kt
│   │   ├── domain/entity/PortfolioPersistenceTest.kt
│   │   ├── dto/request/RequestValidationTest.kt
│   │   ├── dto/response/ResponseSerializationTest.kt
│   │   ├── repository/PortfolioRepositoryPagingTest.kt
│   │   ├── security/JwtTokenProviderTest.kt
│   │   └── service/PortfolioServicesTest.kt
│   ├── src/main/
│   │   ├── java/dev/portfolio/backend/dto/request/patch/PatchFieldValueExtractor.java
│   │   ├── kotlin/dev/portfolio/backend/
│   │   │   ├── config/
│   │   │   │   ├── CorsConfig.kt
│   │   │   │   ├── OpenApiConfig.kt
│   │   │   │   ├── PaginationConfig.kt
│   │   │   │   ├── PortfolioAuthorizationConfig.kt
│   │   │   │   └── SecurityConfig.kt
│   │   │   ├── controller/
│   │   │   │   ├── ApiMediaTypes.kt
│   │   │   │   ├── AuthController.kt
│   │   │   │   ├── CourseController.kt
│   │   │   │   ├── ExperienceController.kt
│   │   │   │   ├── MediaController.kt
│   │   │   │   ├── ProfileController.kt
│   │   │   │   ├── ProjectController.kt
│   │   │   │   └── SkillController.kt
│   │   │   ├── domain/entity/
│   │   │   │   ├── Course.kt
│   │   │   │   ├── Experience.kt
│   │   │   │   ├── Media.kt
│   │   │   │   ├── MediaType.kt
│   │   │   │   ├── PortfolioEntity.kt
│   │   │   │   ├── Profile.kt
│   │   │   │   ├── Project.kt
│   │   │   │   └── Skill.kt
│   │   │   ├── dto/
│   │   │   │   ├── request/
│   │   │   │   │   ├── patch/PatchFieldDeserializer.kt
│   │   │   │   │   ├── CoursePatchRequest.kt
│   │   │   │   │   ├── CourseRequest.kt
│   │   │   │   │   ├── ExperiencePatchRequest.kt
│   │   │   │   │   ├── ExperienceRequest.kt
│   │   │   │   │   ├── LoginRequest.kt
│   │   │   │   │   ├── MediaPatchRequest.kt
│   │   │   │   │   ├── MediaRequest.kt
│   │   │   │   │   ├── PatchField.kt
│   │   │   │   │   ├── ProfilePatchRequest.kt
│   │   │   │   │   ├── ProfileRequest.kt
│   │   │   │   │   ├── ProjectPatchRequest.kt
│   │   │   │   │   ├── ProjectRequest.kt
│   │   │   │   │   ├── RequestFormats.kt
│   │   │   │   │   ├── SkillPatchRequest.kt
│   │   │   │   │   └── SkillRequest.kt
│   │   │   │   └── response/
│   │   │   │       ├── CourseResponse.kt
│   │   │   │       ├── ExperienceResponse.kt
│   │   │   │       ├── LoginResponse.kt
│   │   │   │       ├── MediaResponse.kt
│   │   │   │       ├── ProfileResponse.kt
│   │   │   │       ├── ProjectResponse.kt
│   │   │   │       └── SkillResponse.kt
│   │   │   ├── exception/
│   │   │   │   ├── ApiError.kt
│   │   │   │   ├── DomainExceptions.kt
│   │   │   │   └── GlobalExceptionHandler.kt
│   │   │   ├── repository/
│   │   │   │   ├── CourseRepository.kt
│   │   │   │   ├── ExperienceRepository.kt
│   │   │   │   ├── MediaRepository.kt
│   │   │   │   ├── ProfileRepository.kt
│   │   │   │   ├── ProjectRepository.kt
│   │   │   │   ├── SkillRepository.kt
│   │   │   │   └── SkillsPageRepository.kt
│   │   │   ├── security/
│   │   │   │   ├── AdminAccountProperties.kt
│   │   │   │   ├── JwtProperties.kt
│   │   │   │   ├── JwtTokenProvider.kt
│   │   │   │   ├── PortfolioSecurity.kt
│   │   │   │   └── SecurityErrors.kt
│   │   │   ├── service/
│   │   │   │   ├── impl/
│   │   │   │   │   ├── CourseServiceImpl.kt
│   │   │   │   │   ├── ExperienceServiceImpl.kt
│   │   │   │   │   ├── MediaServiceImpl.kt
│   │   │   │   │   ├── ProfileServiceImpl.kt
│   │   │   │   │   ├── ProjectServiceImpl.kt
│   │   │   │   │   ├── ServiceSupport.kt
│   │   │   │   │   └── SkillServiceImpl.kt
│   │   │   │   ├── mapper/
│   │   │   │   │   ├── RequestMappers.kt
│   │   │   │   │   └── ResponseMappers.kt
│   │   │   │   ├── CourseService.kt
│   │   │   │   ├── ExperienceService.kt
│   │   │   │   ├── MediaService.kt
│   │   │   │   ├── PortfolioOperations.kt
│   │   │   │   ├── PortfolioWriteAuthorization.kt
│   │   │   │   ├── ProfileService.kt
│   │   │   │   ├── ProjectService.kt
│   │   │   │   └── SkillService.kt
│   │   │   └── PortfolioApplication.kt
│   │   └── resources/
│   │       ├── db/migration/V1__initial_schema.sql
│   │       ├── META-INF/services/jakarta.validation.valueextraction.ValueExtractor
│   │       └── application.yml
│   └── build.gradle.kts
├── composeApp/
│   ├── src/
│   │   ├── androidMain/
│   │   │   └── AndroidManifest.xml
│   │   ├── commonMain/kotlin/dev/portfolio/client/
│   │   │   ├── data/
│   │   │   │   ├── mapper/
│   │   │   │   │   ├── CourseMapper.kt
│   │   │   │   │   ├── ExperienceMapper.kt
│   │   │   │   │   ├── ProfileMapper.kt
│   │   │   │   │   ├── ProjectMapper.kt
│   │   │   │   │   └── SkillMapper.kt
│   │   │   │   ├── remote/
│   │   │   │   │   ├── dto/
│   │   │   │   │   │   ├── CourseDto.kt
│   │   │   │   │   │   ├── ExperienceDto.kt
│   │   │   │   │   │   ├── ProfileDto.kt
│   │   │   │   │   │   ├── ProjectDto.kt
│   │   │   │   │   │   └── SkillDto.kt
│   │   │   │   │   ├── ApiService.kt
│   │   │   │   │   └── HttpClientFactory.kt
│   │   │   │   └── repository/
│   │   │   │       ├── CourseRepositoryImpl.kt
│   │   │   │       ├── ExperienceRepositoryImpl.kt
│   │   │   │       ├── ProfileRepositoryImpl.kt
│   │   │   │       ├── ProjectRepositoryImpl.kt
│   │   │   │       └── SkillRepositoryImpl.kt
│   │   │   ├── domain/
│   │   │   │   ├── model/
│   │   │   │   │   ├── Course.kt
│   │   │   │   │   ├── Experience.kt
│   │   │   │   │   ├── Profile.kt
│   │   │   │   │   ├── Project.kt
│   │   │   │   │   └── Skill.kt
│   │   │   │   └── repository/
│   │   │   │       ├── CourseRepository.kt
│   │   │   │       ├── ExperienceRepository.kt
│   │   │   │       ├── ProfileRepository.kt
│   │   │   │       ├── ProjectRepository.kt
│   │   │   │       └── SkillRepository.kt
│   │   │   ├── ui/
│   │   │   │   ├── components/
│   │   │   │   │   ├── ProjectCard.kt
│   │   │   │   │   └── SkillChip.kt
│   │   │   │   ├── screens/
│   │   │   │   │   ├── courses/
│   │   │   │   │   │   ├── CoursesScreen.kt
│   │   │   │   │   │   └── CoursesViewModel.kt
│   │   │   │   │   ├── experience/
│   │   │   │   │   │   ├── ExperienceScreen.kt
│   │   │   │   │   │   └── ExperienceViewModel.kt
│   │   │   │   │   ├── home/
│   │   │   │   │   │   ├── HomeScreen.kt
│   │   │   │   │   │   └── HomeViewModel.kt
│   │   │   │   │   └── projects/
│   │   │   │   │       ├── ProjectsScreen.kt
│   │   │   │   │       └── ProjectsViewModel.kt
│   │   │   │   └── theme/
│   │   │   │       ├── Color.kt
│   │   │   │       ├── Theme.kt
│   │   │   │       └── Type.kt
│   │   │   └── App.kt
│   │   ├── desktopMain/kotlin/dev/portfolio/client/
│   │   │   └── Main.kt
│   │   └── iosMain/kotlin/dev/portfolio/client/
│   │       └── MainViewController.kt
│   └── build.gradle.kts
├── gradle/
│   ├── wrapper/
│   │   ├── gradle-wrapper.jar
│   │   └── gradle-wrapper.properties
│   └── libs.versions.toml
├── .gitignore
├── README.md
├── build.gradle.kts
├── docker-compose.yml
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle.kts
```

</details>

## Ambiente

Use JDK 21 e o Gradle Wrapper incluído. Para Android, instale o SDK 37 e configure `ANDROID_HOME` ou `sdk.dir` em `local.properties`. Para iOS, use macOS com Xcode e o SDK de iOS. O banco local usa Docker Compose.

## Banco e API

Na raiz, configure as variáveis da seção de autenticação, suba o banco e execute a aplicação em primeiro plano.

```sh
docker compose up -d postgres
./gradlew :backend:bootRun
```

O backend usa `localhost:5432/portfolio`. As credenciais locais padrão são `portfolio` e `portfolio_dev`. Para personalizar a conexão, exporte `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` ou `POSTGRES_PORT` no terminal usado pelos dois comandos. O backend também aceita `POSTGRES_HOST`.

O Flyway aplica as migrações PostgreSQL em `backend/src/main/resources/db/migration/` na inicialização. O Hibernate valida os mapeamentos com `ddl-auto: validate`. O Swagger UI fica em [localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) e o contrato OpenAPI em [localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs).

Em um banco existente sem histórico do Flyway, compare e alinhe o esquema com a V1 antes de registrar o baseline na versão 1. Confira em especial as colunas de versão, os índices únicos e as restrições de data, duração e dono de mídia. Faça a conferência em uma cópia do banco e preserve os dados e as sequências de identidade. A configuração padrão do Flyway recusa esquemas não vazios sem histórico.

Para encerrar o banco preservando o volume, execute `docker compose down`.

## Compilar e executar

| Objetivo | Comando na raiz |
| --- | --- |
| Empacotar a API | `./gradlew :backend:bootJar` |
| Abrir o cliente Desktop | `./gradlew :composeApp:run` |
| Gerar a biblioteca Android (AAR) | `./gradlew :composeApp:bundleAndroidMainAar` |
| Gerar o framework iOS para simulador Apple Silicon | `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` |
| Gerar o framework iOS para dispositivo | `./gradlew :composeApp:linkDebugFrameworkIosArm64` |

## Mídias

`Media` guarda a URL do arquivo, o tipo (`IMAGE`, `VIDEO`, `ICON` ou `DOCUMENT`) e uma legenda opcional. Uma mídia pode existir avulsa ou pertencer a um único projeto, experiência ou curso. Para usar o mesmo arquivo em mais de um dono, crie um registro de mídia por vínculo usando a mesma URL.

As chaves estrangeiras ficam em `tb_media`. Use `addMedia` e `removeMedia` no dono para sincronizar os dois lados do vínculo. O Hibernate carrega as associações sob demanda e propaga as operações do dono às suas mídias. Remover uma mídia persistida da coleção ou excluir o dono apaga o registro de mídia. Mídias avulsas podem ser salvas pelo repositório.

A migração inicial inclui a restrição `ck_media_at_most_one_owner` para que uma mídia tenha no máximo um dono também no banco.

O recurso de mídias é exposto em `/api/media`.

## Contratos da API

As rotas base são `/api/profiles`, `/api/projects`, `/api/courses`, `/api/experiences`, `/api/skills` e `/api/media`.

| Método | Caminho relativo à rota base | Sucesso |
| --- | --- | --- |
| GET | Rota base, com `page`, `size` e `sort` opcionais | `200` com `content` e metadados em `page` |
| GET | `/{id}` | `200` com o recurso |
| POST | Rota base | `201` com o recurso criado |
| PUT | `/{id}` | `200` com o recurso substituído |
| PATCH | `/{id}` | `200` com o recurso atualizado |
| DELETE | `/{id}` | `204` |

As respostas de erro usam `timestamp`, `status`, `error`, `message` e `path`. Falhas de validação podem incluir `errors`, uma lista com `field` e `message` por erro. Páginas inválidas retornam `400`, recursos inexistentes retornam `404`, e conflitos de versão, unicidade ou chave estrangeira retornam `409`. Falhas inesperadas retornam `500` com mensagem genérica.

Criação e PUT usam os mesmos DTOs completos. No PUT, campos opcionais omitidos assumem o valor padrão do contrato. Os DTOs de PATCH distinguem três estados.

| JSON | Efeito ao aplicar o PATCH |
| --- | --- |
| Campo omitido | Preservar o valor atual. |
| Campo opcional com `null` | Solicitar a limpeza do valor. |
| Campo obrigatório com `null` | Rejeitar o payload. |
| Campo enviado com valor, inclusive `0` ou `[]` | Validar e substituir o valor atual. Uma lista vazia remove os vínculos com skills. |

O PATCH aceita `application/merge-patch+json` e `application/json`. O serviço verifica a existência dos IDs, passa o recurso e seu perfil pelo gancho de autorização e valida datas e vínculos no estado final. Remover do dono uma mídia persistida aciona `orphanRemoval`. Os DTOs de PATCH de projeto, curso e experiência omitem `profileId` porque o vínculo é definido na criação.

Para executar apenas os testes dos DTOs, rode `./gradlew :backend:test --tests 'dev.portfolio.backend.dto.*'`.
Para os testes da API, rode `./gradlew :backend:test --tests 'dev.portfolio.backend.controller.*'`.

## Autenticação JWT

Configure as credenciais no ambiente do backend. O administrador usa e-mail e um hash BCrypt. O comando `htpasswd` solicita a senha interativamente.

```sh
export JWT_SECRET="$(openssl rand -base64 32)"
export ADMIN_EMAIL='admin@example.com'
export ADMIN_PASSWORD_HASH="$(htpasswd -nBC 12 admin | cut -d: -f2-)"
```

Mantenha a mesma chave de assinatura entre reinícios e instâncias que aceitam os mesmos tokens. A validade padrão é de 15 minutos e pode ser configurada com `JWT_EXPIRATION`. Emissor e audiência são configuráveis via `JWT_ISSUER` e `JWT_AUDIENCE`.

`POST /api/auth/login` recebe `email` e `password` em JSON. O cliente recebe `accessToken`, `tokenType`, `expiresIn` em segundos e `user` com e-mail e autoridades. Envie `Authorization: Bearer <accessToken>` nas escritas ou cole o token em **Authorize** no Swagger.

As leituras `GET /api/**` e a documentação são públicas. As escritas do portfólio exigem `ROLE_ADMIN`. Sem token válido, a API retorna `401`. Com token válido e sem a autoridade necessária, retorna `403`. O servidor valida o token em cada requisição e o cliente pode descartá-lo ao sair.

## Repositórios e serviços

As listagens recebem `Pageable` e retornam `Page`. Para perfil, projeto, curso e experiência, a consulta paginada seleciona IDs e tem um `countQuery` explícito. Consultas separadas carregam skills e mídias em lote, com um fetch por coleção. Os serviços preservam a ordem da página e usam o ID para desempatar. Skill e mídia são paginadas diretamente e os DTOs de mídia usam apenas os IDs dos donos.

Criação, PUT, PATCH e exclusão têm transações de escrita. O PUT de projeto, curso ou experiência conserva o perfil original. Uma mídia avulsa pode receber um dono, e a remoção de uma mídia já vinculada ocorre pela operação de exclusão. Skills em uso e perfis com filhos exigem a remoção prévia das referências.

A migração inicial inclui índices únicos em `upper(email)` e `upper(name)`. As entidades usam uma coluna de versão para detectar escritas concorrentes. Ao receber `409` por conflito de versão, recarregue o registro antes de reenviar a alteração.

`PortfolioReader` e `PortfolioWriter` separam os contratos de leitura e mutação. A política padrão de `PortfolioWriteAuthorization` exige `ROLE_ADMIN` também nas mutações chamadas diretamente pelos serviços. O contrato recebe a ação, o recurso e o perfil proprietário para permitir políticas específicas.

## Testes de persistência

Na raiz, rode a suíte JPA com H2 em memória.

```sh
./gradlew :backend:test
```

Para rodar a mesma suíte com PostgreSQL, use um **banco descartável e exclusivo para testes**. O Hibernate cria e remove as tabelas mapeadas (`create-drop`). Exporte `PORTFOLIO_TEST_JDBC_PASSWORD` se o banco exigir senha.

```sh
PORTFOLIO_TEST_JDBC_URL=jdbc:postgresql://localhost:5432/portfolio_jpa_test \
PORTFOLIO_TEST_JDBC_USER=portfolio_test \
./gradlew :backend:test
```

O relatório fica em `backend/build/reports/tests/test/index.html`.
