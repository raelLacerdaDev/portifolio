plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.jpa)
    alias(libs.plugins.kotlin.spring)
    alias(libs.plugins.spring.boot)
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        freeCompilerArgs.add("-Xemit-jvm-type-annotations")
    }
}

dependencies {
    implementation(platform(libs.spring.bom))
    implementation(libs.spring.web)
    implementation(libs.spring.jpa)
    implementation(libs.spring.flyway)
    implementation(libs.spring.validation)
    implementation(libs.spring.security)
    implementation(libs.spring.resource.server)
    implementation(libs.springdoc)
    implementation(libs.jackson.kotlin)
    implementation(kotlin("reflect"))
    runtimeOnly(libs.postgresql)
    runtimeOnly(libs.flyway.postgresql)
    testImplementation(libs.spring.test.jpa)
    testImplementation(libs.spring.test.webmvc)
    testImplementation(libs.spring.test.security)
    testImplementation(libs.mockito.kotlin)
    testRuntimeOnly(libs.h2)
    testRuntimeOnly(libs.junit.launcher)
}

tasks.test {
    useJUnitPlatform()
    inputs.properties(
        "testJdbcUrl" to providers.environmentVariable("PORTFOLIO_TEST_JDBC_URL").orElse(""),
        "testJdbcUser" to providers.environmentVariable("PORTFOLIO_TEST_JDBC_USER").orElse(""),
    )
}
