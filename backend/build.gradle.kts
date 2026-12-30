import org.gradle.api.tasks.testing.logging.TestLogEvent
import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    java
    id("org.springframework.boot") version "4.2.1"
    id("com.diffplug.spotless") version "8.12.0"
}

group = "com.budgevity"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation(platform("org.springframework.modulith:spring-modulith-bom:2.2.0"))
    implementation("org.springframework.modulith:spring-modulith-starter-core")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-flyway")
    implementation("org.flywaydb:flyway-database-postgresql")
    runtimeOnly("org.postgresql:postgresql")
    // Starts compose.yml on bootRun. Left out of the packaged jar and of the tests.
    // bootJar resolves this configuration on its own, so it needs the BOM too.
    developmentOnly(platform(SpringBootPlugin.BOM_COORDINATES))
    developmentOnly("org.springframework.boot:spring-boot-docker-compose")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.modulith:spring-modulith-starter-test")
    testImplementation("com.tngtech.archunit:archunit:1.5.1")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Runs spotlessCheck as part of check, and so of build. spotlessApply rewrites the files.
// Line endings follow .gitattributes.
spotless {
    java {
        palantirJavaFormat("2.103.0")
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.test {
    useJUnitPlatform()
    // Files outside backend/ that tests read: without this, a change to them alone skips the tests.
    inputs.files("../.env.example", "../CLAUDE.md", "../.claude/rules/backend.md",
        "../database/init/01-create-users.sh", "../compose.yml")
        .withPathSensitivity(PathSensitivity.RELATIVE)
    testLogging {
        events(TestLogEvent.PASSED, TestLogEvent.FAILED, TestLogEvent.SKIPPED)
    }
    // The tests never load the developer's .env: this points application.properties at no file.
    systemProperty("budgevity.env-file", "build/no-env-file")
    // Nor the passwords of the shell, so that a test can leave one out.
    listOf("DB_ADMIN_PASSWORD", "DB_MIGRATION_PASSWORD", "DB_APP_PASSWORD").forEach { environment.remove(it) }
    // Effective build settings, so that tests assert what Gradle applies rather than the script text.
    systemProperty("budgevity.build.group", project.group.toString())
    systemProperty("budgevity.build.toolchain", java.toolchain.languageVersion.get().asInt())
    systemProperty("budgevity.build.loggedTestEvents", testLogging.events.joinToString(",") { it.name })
}
