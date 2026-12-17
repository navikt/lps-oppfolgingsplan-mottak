import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar

group = "no.nav.syfo"
version = "1.0"

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.allopen)
    alias(libs.plugins.spotless)
    alias(libs.plugins.shadow)
    alias(libs.plugins.ktlint)
}

allOpen {
    annotation("no.nav.syfo.annotation.Mockable")
}

repositories {
    mavenCentral()
    maven(url = "https://packages.confluent.io/maven/")
    maven(url = "https://github-package-registry-mirror.gc.nav.no/cached/maven-release")
}

dependencies {
    // Ktor server
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.logging)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.jackson)
    implementation(libs.ktor.client.apache5.jvm)

    // Auth
    implementation(libs.ktor.server.auth)
    implementation(libs.ktor.server.auth.jwt)
    implementation(libs.java.jwt)
    implementation(libs.nimbus.jose.jwt)

    // API
    implementation(libs.javax.ws.rs.api)
    implementation(libs.ktor.server.swagger)
    implementation(libs.ktor.server.cors)
    implementation(libs.ktor.server.status.pages)
    implementation(libs.ktor.server.call.id)

    // Database
    implementation(libs.postgresql)
    implementation(libs.hikaricp)
    implementation(libs.flyway.core)
    implementation(libs.flyway.database.postgresql)

    // Logging
    implementation(libs.slf4j.api)
    implementation(libs.logback.classic)
    implementation(libs.logstash.logback.encoder)

    // Metrics and Prometheus
    implementation(libs.ktor.server.metrics.micrometer)
    implementation(libs.micrometer.registry.prometheus)
    implementation(libs.prometheus.simpleclient.common)
    implementation(libs.prometheus.simpleclient.hotspot)
    implementation(libs.prometheus.simpleclient.pushgateway)

    // JSON/XML parsing
    implementation(libs.jackson.datatype.jsr310)
    implementation(libs.gson)
    implementation(libs.jackson.module.kotlin)

    // Kafka
    implementation(libs.kafka.clients)
    implementation(libs.kafka.scala) {
        exclude(group = "log4j")
    }
    implementation(libs.avro)
    implementation(libs.kafka.avro.serializer) {
        // Use the declared Apache client. Confluent's 8.x client pulls the obsolete org.lz4 artifact.
        exclude(group = "org.apache.kafka", module = "kafka-clients")
        exclude(group = "log4j", module = "log4j")
    }
    implementation(libs.oppfolgingsplanlps)

    // Testing
    testImplementation(kotlin("test"))
    testImplementation(libs.ktor.server.test.host)
    testImplementation(libs.ktor.client.mock)
    testImplementation(libs.kotlin.test)
    testImplementation(libs.kotest.runner.junit5.jvm)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotest.property)
    testImplementation(libs.kotest.assertions.ktor)
    testImplementation(libs.mockk)
    testImplementation(libs.kotest.extensions.testcontainers)
    testImplementation(libs.testcontainers.core)
    testImplementation(libs.testcontainers.postgresql)

    constraints {
        implementation(libs.lz4.java) {
            because("GHSA-mcr4-qmvw-px4g, GHSA-gm45-99xc-r7wv, GHSA-343h-94h5-c4wr, GHSA-48mj-8f7c-7qfm")
        }
        implementation(libs.snappy.java) {
            because("GHSA-gwq9-9ffj-mvrv, GHSA-q233-g92q-qxp6, GHSA-xqrx-qh46-34m7")
        }
        // Guava comes transitively from jwks-rsa and kafka-schema-registry-client
        implementation(libs.guava) {
            because("CVE-2026-102554")
        }
        // Jackson 3 comes transitively from logstash-logback-encoder
        lockConstraintToVersion(libs.versions.logstash.get(), "9.0") {
            implementation(libs.jackson3.core) {
                because("CVE-2026-29062 (GHSA-6v53-7c9g-w56r)")
            }
            implementation(libs.jackson3.databind) {
                because("CVE-2026-54512 (GHSA-j3rv-43j4-c7qm)")
            }
        }
    }
}

configurations.implementation {
    exclude(group = "com.fasterxml.jackson.module", module = "jackson-module-scala_2.13")
}

kotlin {
    jvmToolchain(25)
}

java.toolchain {
    languageVersion.set(JavaLanguageVersion.of(25))
}

tasks {
    withType<ShadowJar> {
        filesMatching("META-INF/services/**") {
            duplicatesStrategy = DuplicatesStrategy.INCLUDE
        }
        mergeServiceFiles()
        isZip64 = true
        manifest {
            attributes(
                mapOf(
                    "Main-Class" to "no.nav.syfo.AppKt",
                ),
            )
        }
    }
    withType<Test> {
        useJUnitPlatform()
    }
    named("check") {
        dependsOn("ktlintCheck")
    }
}

fun DependencyConstraintHandlerScope.lockConstraintToVersion(
    dependencyVersion: String,
    lockToVersion: String,
    block: DependencyConstraintHandlerScope.() -> Unit,
) {
    if (dependencyVersion == lockToVersion) {
        block()
    } else {
        throw GradleException(
            "Dependency locked to: $lockToVersion. " +
                "Current version: $dependencyVersion. " +
                "Remove override or bump locked version.",
        )
    }
}
