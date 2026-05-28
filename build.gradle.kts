plugins {
    kotlin("jvm") version "1.9.0"
    application
}

group = "com.taskmanager"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.google.code.gson:gson:2.10.1")
}

application {
    mainClass.set("com.taskmanager.MainKt")
}

tasks.withType<Jar> {
    manifest {
        attributes["Main-Class"] = "com.taskmanager.MainKt"
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(sourceSets.main.get().output)
    dependsOn(configurations.runtimeClasspath)
    from({
        configurations.runtimeClasspath.get().filter { it.exists() }.map { if (it.isDirectory) it else zipTree(it) }
    })
}