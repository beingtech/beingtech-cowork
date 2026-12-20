plugins {
    id("java")
    // Security vulnerability scanning
    id("org.owasp.dependencycheck") version "13.0.0"

    // Dependency update suggestions
    id("io.github.ben-manes.versions") version "0.67.0"
}

// Define the lucene version as a Kotlin top-level val. The previous `ext {}` block
// is Groovy DSL syntax and causes "Unresolved reference 'luceneVersion'" in
// Kotlin Gradle scripts.
val luceneVersion = "10.6.1"
val jettyVersion = "12.1.16"

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.google.adk:google-adk:1.16.0")
    implementation("com.google.inject:guice:7.0.0")
    implementation("org.slf4j:slf4j-api:2.0.20")
    implementation("org.apache.lucene:lucene-core:${luceneVersion}")
    implementation("org.apache.lucene:lucene-queryparser:${luceneVersion}")
    implementation("org.eclipse.jetty:jetty-server:${jettyVersion}")
    implementation("org.apache.pdfbox:pdfbox:3.0.8")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.20.1")

    runtimeOnly("ch.qos.logback:logback-classic:1.5.38")

    testImplementation(platform("org.junit:junit-bom:5.14.5"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

tasks.register("securityAudit") {
    group = "verification"
    description = "Checks dependency vulnerabilities and available updates."

    dependsOn(
        "dependencyUpdates"
    )
}