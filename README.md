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
│   ├── src/test/kotlin/dev/portfolio/backend/domain/entity/
│   │   └── PortfolioPersistenceTest.kt
│   ├── src/main/
│   │   ├── kotlin/dev/portfolio/backend/
│   │   │   ├── config/
│   │   │   │   ├── CorsConfig.kt
│   │   │   │   └── OpenApiConfig.kt
│   │   │   ├── controller/
│   │   │   │   ├── CourseController.kt
│   │   │   │   ├── ExperienceController.kt
│   │   │   │   ├── ProfileController.kt
│   │   │   │   ├── ProjectController.kt
│   │   │   │   └── SkillController.kt
│   │   │   ├── domain/entity/
│   │   │   │   ├── Course.kt
│   │   │   │   ├── Experience.kt
│   │   │   │   ├── PortfolioEntity.kt
│   │   │   │   ├── Profile.kt
│   │   │   │   ├── Project.kt
│   │   │   │   └── Skill.kt
│   │   │   ├── dto/
│   │   │   │   ├── request/
│   │   │   │   │   ├── CourseRequest.kt
│   │   │   │   │   ├── ExperienceRequest.kt
│   │   │   │   │   ├── ProfileRequest.kt
│   │   │   │   │   ├── ProjectRequest.kt
│   │   │   │   │   └── SkillRequest.kt
│   │   │   │   └── response/
│   │   │   │       ├── CourseResponse.kt
│   │   │   │       ├── ExperienceResponse.kt
│   │   │   │       ├── ProfileResponse.kt
│   │   │   │       ├── ProjectResponse.kt
│   │   │   │       └── SkillResponse.kt
│   │   │   ├── exception/
│   │   │   │   └── GlobalExceptionHandler.kt
│   │   │   ├── repository/
│   │   │   │   ├── CourseRepository.kt
│   │   │   │   ├── ExperienceRepository.kt
│   │   │   │   ├── ProfileRepository.kt
│   │   │   │   ├── ProjectRepository.kt
│   │   │   │   └── SkillRepository.kt
│   │   │   ├── service/
│   │   │   │   ├── impl/
│   │   │   │   │   ├── CourseServiceImpl.kt
│   │   │   │   │   ├── ExperienceServiceImpl.kt
│   │   │   │   │   ├── ProfileServiceImpl.kt
│   │   │   │   │   ├── ProjectServiceImpl.kt
│   │   │   │   │   └── SkillServiceImpl.kt
│   │   │   │   ├── CourseService.kt
│   │   │   │   ├── ExperienceService.kt
│   │   │   │   ├── ProfileService.kt
│   │   │   │   ├── ProjectService.kt
│   │   │   │   └── SkillService.kt
│   │   │   └── PortfolioApplication.kt
│   │   └── resources/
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

Na raiz, suba o banco e execute a aplicação em primeiro plano.

```sh
docker compose up -d postgres
./gradlew :backend:bootRun
```

O backend usa `localhost:5432/portfolio`. As credenciais locais padrão são `portfolio` e `portfolio_dev`. Para personalizar a conexão, exporte `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` ou `POSTGRES_PORT` no terminal usado pelos dois comandos. O backend também aceita `POSTGRES_HOST`.

O Hibernate está configurado com `ddl-auto: none`. O esquema do ambiente da API precisa ser criado ou atualizado por migração antes de persistir dados. O Swagger UI fica em [localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) e o contrato OpenAPI em [localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs).

Para encerrar o banco preservando o volume, execute `docker compose down`.

## Compilar e executar

| Objetivo | Comando na raiz |
| --- | --- |
| Empacotar a API | `./gradlew :backend:bootJar` |
| Abrir o cliente Desktop | `./gradlew :composeApp:run` |
| Gerar a biblioteca Android (AAR) | `./gradlew :composeApp:bundleAndroidMainAar` |
| Gerar o framework iOS para simulador Apple Silicon | `./gradlew :composeApp:linkDebugFrameworkIosSimulatorArm64` |
| Gerar o framework iOS para dispositivo | `./gradlew :composeApp:linkDebugFrameworkIosArm64` |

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
