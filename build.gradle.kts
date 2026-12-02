plugins{
    id("java")
    id("maven-publish")
    id("com.github.ben-manes.versions") version "0.54.0"
}

group = "io.gdussine"
version = "2.0.0"

repositories{
    mavenCentral()
}

// Development tools (Launcher, enum generation): compiled against the library
// but kept out of its jar and publication.
val tools: SourceSet by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output
    runtimeClasspath += sourceSets.main.get().output
}
configurations[tools.implementationConfigurationName].extendsFrom(configurations.implementation.get())
configurations[tools.runtimeOnlyConfigurationName].extendsFrom(configurations.runtimeOnly.get())

tasks.register<JavaExec>("run") {
    group = "application"
    description = "Runs the development Launcher (tools source set)."
    classpath = tools.runtimeClasspath
    mainClass.set("irelia.tools.Launcher")
    workingDir = rootDir
}

tasks.register<JavaExec>("generateEnums") {
    group = "tools"
    description = "Regenerates Champions and QueueTypes from live data. -Ptargets=champions,queues"
    classpath = tools.runtimeClasspath
    mainClass.set("irelia.tools.EnumGenerator")
    workingDir = rootDir
    args = (findProperty("targets") as String?)?.split(",") ?: emptyList()
}

// Safety net: a local API key must never be packaged.
tasks.jar {
    exclude("**/secrets.properties")
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
    repositories {
        mavenLocal()
    }
}

dependencies{
    implementation(libs.jackson.core)
    implementation(libs.jackson.xml)
    implementation(libs.slf4j.api)
    runtimeOnly(libs.logback.classic)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
    testRuntimeOnly (libs.logback.classic)
}

// `test` runs the unit tests only (no API key needed), so `gradle build` works anywhere.
tasks.test {
    useJUnitPlatform {
        excludeTags("APITest")
    }
}

// Integration tests against the live Riot API: need a key (see ApiKey), never part of `build`.
val integrationTest by tasks.registering(Test::class) {
    group = "verification"
    description = "Runs the @Tag(\"APITest\") tests against the live Riot API (needs a key)."
    testClassesDirs = sourceSets.test.get().output.classesDirs
    classpath = sourceSets.test.get().runtimeClasspath
    useJUnitPlatform {
        includeTags("APITest")
    }
    shouldRunAfter(tasks.test)
}

tasks.withType<Test>().configureEach {
    testLogging {
        events("passed", "skipped", "failed", "standardOut", "standardError")
        showExceptions = true
        showCauses = true
        showStackTraces = true
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showStandardStreams = true
    }
}
