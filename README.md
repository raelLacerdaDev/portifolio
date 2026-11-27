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
│   ├── sql/case-insensitive-uniqueness.sql
│   ├── src/test/kotlin/dev/portfolio/backend/
│   │   ├── domain/entity/PortfolioPersistenceTest.kt
│   │   ├── dto/request/RequestValidationTest.kt
│   │   ├── dto/response/ResponseSerializationTest.kt
│   │   ├── repository/PortfolioRepositoryPagingTest.kt
│   │   └── service/PortfolioServicesTest.kt
│   ├── src/main/
│   │   ├── java/dev/portfolio/backend/dto/request/patch/PatchFieldValueExtractor.java
│   │   ├── kotlin/dev/portfolio/backend/
│   │   │   ├── config/
│   │   │   │   ├── CorsConfig.kt
│   │   │   │   ├── OpenApiConfig.kt
│   │   │   │   └── PortfolioAuthorizationConfig.kt
│   │   │   ├── controller/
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
│   │   │   │       ├── MediaResponse.kt
│   │   │   │       ├── ProfileResponse.kt
│   │   │   │       ├── ProjectResponse.kt
│   │   │   │       └── SkillResponse.kt
│   │   │   ├── exception/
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

## Mídias

`Media` guarda a URL do arquivo, o tipo (`IMAGE`, `VIDEO`, `ICON` ou `DOCUMENT`) e uma legenda opcional. Uma mídia pode existir avulsa ou pertencer a um único projeto, experiência ou curso. Para usar o mesmo arquivo em mais de um dono, crie um registro de mídia por vínculo usando a mesma URL.

As chaves estrangeiras ficam em `tb_media`. Use `addMedia` e `removeMedia` no dono para sincronizar os dois lados do vínculo. O Hibernate carrega as associações sob demanda e propaga as operações do dono às suas mídias. Remover uma mídia persistida da coleção ou excluir o dono apaga o registro de mídia. Mídias avulsas podem ser salvas pelo repositório.

Em um banco com `ddl-auto: none`, aplique uma migração com a restrição `ck_media_at_most_one_owner`. Se a tabela já contiver mídias com múltiplos donos, separe os vínculos em registros distintos antes de aplicar a restrição.

Os contratos REST ficam em `GET /media`, `POST /media` e `GET`, `PUT` e `DELETE /media/{id}`. Os métodos do controller e do serviço são pontos de implementação com `TODO()`.

## Contratos da API

Criação e PUT usam os mesmos DTOs completos. No PUT, campos opcionais omitidos assumem o valor padrão do contrato. Os DTOs de PATCH distinguem três estados.

| JSON | Efeito ao aplicar o PATCH |
| --- | --- |
| Campo omitido | Preservar o valor atual. |
| Campo opcional com `null` | Solicitar a limpeza do valor. |
| Campo obrigatório com `null` | Rejeitar o payload. |
| Campo enviado com valor, inclusive `0` ou `[]` | Validar e substituir o valor atual. Uma lista vazia remove os vínculos com skills. |

Ao implementar o endpoint PATCH, use `application/merge-patch+json` e `@Valid`. O serviço precisa verificar a existência e a autorização dos IDs, validar as datas e os vínculos no estado final e preservar as regras de propriedade das entidades. Remover do dono uma mídia persistida aciona `orphanRemoval`. Os DTOs de PATCH de projeto, curso e experiência omitem `profileId` porque o vínculo é definido na criação.

Para executar apenas os testes dos DTOs, rode `./gradlew :backend:test --tests 'dev.portfolio.backend.dto.*'`.

## Repositórios e serviços

As listagens recebem `Pageable` e retornam `Page`. Para perfil, projeto, curso e experiência, a consulta paginada seleciona IDs e tem um `countQuery` explícito. Consultas separadas carregam skills e mídias em lote, com um fetch por coleção. Os serviços preservam a ordem da página e usam o ID para desempatar. Skill e mídia são paginadas diretamente e os DTOs de mídia usam apenas os IDs dos donos.

Criação, PUT, PATCH e exclusão têm transações de escrita. O PUT de projeto, curso ou experiência conserva o perfil original. Uma mídia avulsa pode receber um dono, e a remoção de uma mídia já vinculada ocorre pela operação de exclusão. Skills em uso e perfis com filhos exigem a remoção prévia das referências.

Em PostgreSQL, aplique `backend/sql/case-insensitive-uniqueness.sql` após criar o esquema. Os índices únicos em `upper(email)` e `upper(name)` protegem contra gravações concorrentes. Separe ou corrija eventuais duplicatas existentes antes de aplicar os índices.

`PortfolioReader` e `PortfolioWriter` separam os contratos de leitura e mutação. A implementação padrão de `PortfolioWriteAuthorization` permite as operações no ambiente atual. Uma futura integração OAuth2 pode fornecer um bean que valide a ação, o recurso e o perfil proprietário.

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
