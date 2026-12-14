plugins {
    java
    id("org.springframework.boot") version "3.5.16"
}

extra["drillDatabase"] = "mysql"
apply(from = rootProject.file("gradle/boot-drill.gradle.kts"))

dependencies {
    testImplementation("org.flywaydb:flyway-core")
}
