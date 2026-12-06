plugins {
    id("org.springframework.boot")
}

dependencies {
    implementation(project(":common"))
    implementation(libs.spring.boot.starter.actuator)
    // Validates Microsoft Entra ID tokens (signature via tenant JWKS, issuer, audience) - UM-03.1
    implementation(libs.spring.security.oauth2.jose)
    implementation(libs.spring.kafka)
    implementation(libs.flyway.core)
    implementation(libs.flyway.mysql)
    runtimeOnly(libs.mysql.connector.j)
    implementation(libs.mapstruct)
    annotationProcessor(libs.mapstruct.processor)
    implementation(libs.springdoc.openapi.webmvc.ui)

    testImplementation(project(path = ":common", configuration = "testArtifacts"))
    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.security.test)
    testImplementation(libs.spring.boot.testcontainers)
    testImplementation(libs.testcontainers.junit.jupiter)
    testImplementation(libs.testcontainers.mysql)
    testImplementation(libs.testcontainers.kafka)
}

tasks.bootJar {
    archiveFileName.set("identity-service.jar")
}

tasks.jar {
    enabled = false
}
