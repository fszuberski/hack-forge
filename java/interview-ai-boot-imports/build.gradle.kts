plugins {
    java
    id("org.springframework.boot") version "3.5.16"
}

apply(from = rootProject.file("gradle/boot-drill.gradle.kts"))
