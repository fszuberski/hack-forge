// Applied after the Java and Spring Boot plugins, including in the standalone starter zip.
plugins.withType<JavaPlugin> {
    extensions.configure<JavaPluginExtension> {
        toolchain.languageVersion = JavaLanguageVersion.of(17)
    }

    repositories { mavenCentral() }

    val database = project.findProperty("drillDatabase") ?: "postgresql"
    dependencies {
        "implementation"(platform("org.springframework.boot:spring-boot-dependencies:3.5.16"))
        "implementation"("org.springframework.boot:spring-boot-starter-web")
        when (database) {
            "postgresql" -> {
                "implementation"("org.springframework.boot:spring-boot-starter-jdbc")
                "runtimeOnly"("org.postgresql:postgresql")
            }
            "mysql" -> {
                "implementation"("org.springframework.boot:spring-boot-starter-data-jpa")
                "implementation"("org.springframework.boot:spring-boot-starter-validation")
                "runtimeOnly"("org.flywaydb:flyway-core")
                "runtimeOnly"("org.flywaydb:flyway-mysql")
                "runtimeOnly"("com.mysql:mysql-connector-j")
            }
            else -> error("Unknown drill database: $database")
        }
        "runtimeOnly"("org.testcontainers:$database")
        "testImplementation"("org.springframework.boot:spring-boot-starter-test")
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
    }

    tasks.named<Test>("test") {
        useJUnitPlatform { excludeTags("interview") }
    }

    val tests = extensions.getByType<SourceSetContainer>()["test"]
    tasks.register<Test>("interviewTest") {
        group = "verification"
        description = "Run the unfinished interview requirements (expected to fail initially)."
        testClassesDirs = tests.output.classesDirs
        classpath = tests.runtimeClasspath
        useJUnitPlatform { includeTags("interview") }
        shouldRunAfter("test")
    }

    tasks.register<Zip>("starterZip") {
        group = "distribution"
        description = "Package a standalone project without the live brief or solution notes."
        archiveFileName.set("${project.name}.zip")
        from(rootDir) {
            include("gradle/wrapper/*", "gradle/boot-drill.gradle.kts", "gradlew", "gradlew.bat")
            filesMatching("gradlew") { permissions { unix("755") } }
        }
        from(projectDir) {
            include("build.gradle.kts", "README.md", "src/**")
        }
    }
}
