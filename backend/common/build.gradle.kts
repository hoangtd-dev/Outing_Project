// Cross-cutting building blocks (GEN-01..09). No business logic.
plugins {
    `java-library`
}

dependencies {
    api(libs.spring.boot.starter.web)
    api(libs.spring.boot.starter.data.jpa)
    api(libs.spring.boot.starter.validation)
    api(libs.spring.boot.starter.security)
    // Access tokens: Nimbus JOSE (JWS RS256 verification, JWKS parsing)
    api(libs.spring.security.oauth2.jose)
    // Revocation stream (identity.* topics) consumed into the local denylist
    api(libs.spring.kafka)

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.security.test)
    testImplementation(libs.testcontainers.junit.jupiter)
    testImplementation(libs.testcontainers.kafka)
}

// Shares test helpers (TestTokens: key pairs + token minting) with the services' tests
val testJar by tasks.registering(Jar::class) {
    archiveClassifier.set("tests")
    from(sourceSets.test.get().output)
}
val testArtifacts by configurations.creating {
    isCanBeConsumed = true
    isCanBeResolved = false
}
artifacts { add(testArtifacts.name, testJar) }
