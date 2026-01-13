// ============================================================
// 🔧 THIRD-PARTY DEPENDENCIES - ADD YOUR DEPENDENCIES HERE
// ============================================================
//
// Add external library dependencies from Maven Central, Google Maven, etc.
// Examples are provided below - uncomment and modify as needed.

repositories {
    mavenCentral()
    maven { url = uri("https://repository.jboss.org/nexus/content/groups/public/") }
    maven { url = uri("https://repo.maven.apache.org/maven2/") }
    maven { url = uri("https://jcenter.bintray.com/") }
    maven { url = uri("https://maven.repository.redhat.com/ga/") }
} 

dependencies {
    // ========== Logging (Examples - Uncomment if needed) ==========
    // add("implementation", "org.apache.logging.log4j:log4j-core:2.20.0")
    // add("implementation", "org.apache.logging.log4j:log4j-api:2.20.0")
    // add("implementation", "org.slf4j:slf4j-api:2.0.9")
    // add("implementation", "ch.qos.logback:logback-classic:1.4.14")

    // ========== JSON Processing (Examples) ==========
    // add("implementation", "com.fasterxml.jackson.core:jackson-databind:2.16.0")
    // add("implementation", "com.fasterxml.jackson.core:jackson-core:2.16.0")
    // add("implementation", "com.fasterxml.jackson.core:jackson-annotations:2.16.0")
    // add("implementation", "com.google.code.gson:gson:2.10.1")

    // ========== HTTP Clients (Examples) ==========
    // add("implementation", "org.apache.httpcomponents.client5:httpclient5:5.3")
    // add("implementation", "com.squareup.okhttp3:okhttp:4.12.0")

    // ========== Database (Examples) ==========
    // add("implementation", "org.hibernate:hibernate-core:6.4.0.Final")
    // add("implementation", "mysql:mysql-connector-java:8.0.33")
    // add("implementation", "org.postgresql:postgresql:42.7.1")

    // ========== Utilities (Examples) ==========
    // add("implementation", "org.apache.commons:commons-lang3:3.14.0")
    // add("implementation", "com.google.guava:guava:32.1.3-jre")

    // ========== Testing (Included by default) ==========
    add("testImplementation", "org.junit.jupiter:junit-jupiter:5.10.1")
    add("testImplementation", "org.junit.jupiter:junit-jupiter-api:5.10.1")
    add("testImplementation", "org.junit.jupiter:junit-jupiter-engine:5.10.1")
    add("testImplementation", "org.mockito:mockito-core:5.8.0")
    add("testImplementation", "org.mockito:mockito-junit-jupiter:5.8.0")
    add("testImplementation", "org.assertj:assertj-core:3.24.2")

    // ========== YOUR DEPENDENCIES BELOW ==========
    // Add your project-specific third-party dependencies here
    // Example:
    // add("implementation", "your.group:artifact:version")
}
