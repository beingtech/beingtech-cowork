plugins {
    id("java")
}

// Define the lucene version as a Kotlin top-level val. The previous `ext {}` block
// is Groovy DSL syntax and causes "Unresolved reference 'luceneVersion'" in
// Kotlin Gradle scripts.
val luceneVersion = "10.5.0"

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.google.adk:google-adk:1.5.0")
    implementation("com.google.inject:guice:7.0.0")
    implementation("org.slf4j:slf4j-api:2.0.17")
    implementation("org.apache.lucene:lucene-core:${luceneVersion}")
    implementation("org.apache.pdfbox:pdfbox:3.0.8")

    runtimeOnly("ch.qos.logback:logback-classic:1.5.18")

    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}