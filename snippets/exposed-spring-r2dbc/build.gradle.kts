plugins {
    kotlin("jvm") version "2.3.21"
    kotlin("plugin.spring") version "2.3.21"
    id("org.springframework.boot") version "4.1.2"
    id("io.spring.dependency-management") version "1.1.7"
    id("org.graalvm.buildtools.native") version "1.1.14"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"
description = "exposed-spring-r2dbc"

kotlin {
    jvmToolchain(17)

    compilerOptions {
        freeCompilerArgs.add("-Xjsr305=strict")
    }
}

// Exposed requires a newer kotlinx-coroutines than the version managed by Spring Boot,
// so the managed version must be overridden to avoid it being downgraded.
extra["kotlin-coroutines.version"] = "1.11.0"

repositories {
    // The R2DBC starter is not yet published to Maven Central.
    // Resolve Exposed artifacts from a local build (`./gradlew publishToMavenLocal` in the Exposed repository).
    mavenLocal {
        content { includeGroup("org.jetbrains.exposed") }
    }
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webflux")
    implementation("org.jetbrains.kotlin:kotlin-reflect")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")

    implementation("io.r2dbc:r2dbc-h2")
    implementation("org.jetbrains.exposed:exposed-spring-boot4-starter-r2dbc:1.6.1")

    testImplementation("org.springframework.boot:spring-boot-starter-webflux-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// Spring Boot 4 requires GraalVM 25 or later to build a native image, regardless of the JVM toolchain used above
tasks.named<org.springframework.boot.gradle.tasks.bundling.BootBuildImage>("bootBuildImage") {
    environment.put("BP_JVM_VERSION", "25")
}
