// Common build configuration for all OnlineSales shared libraries
// This file is shared across all projects via gradle-wrapper submodule

import org.gradle.api.tasks.bundling.Jar
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.jvm.tasks.Jar as JarTask
import java.net.URI

// Apply plugins using old syntax (plugins {} block not allowed in included scripts)
apply(plugin = "java-library")
apply(plugin = "maven-publish")

// Common group for all shared libraries
group = "com.sokrati.shared"

// Java version configuration - common for all projects
configure<JavaPluginExtension> {
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25

    // Generate sources and javadoc jars
    withSourcesJar()
    withJavadocJar()
}

// Common source directory structure (Maven standard)
configure<SourceSetContainer> {
    named("main") {
        java {
            setSrcDirs(listOf("src/main/java"))
        }
        resources {
            setSrcDirs(listOf("src/main/resources"))
        }
    }
    named("test") {
        java {
            setSrcDirs(listOf("src/test/java"))
        }
        resources {
            setSrcDirs(listOf("src/test/resources"))
        }
    }
}

// Common compile configuration
tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.debugOptions.debugLevel = "lines,vars,source"
    options.compilerArgs.addAll(listOf("-Xlint:unchecked", "-Xlint:deprecation"))
}

// Use JUnit 5 (JUnit Platform) for tests
tasks.withType<Test> {
    useJUnitPlatform()
}

// Common JAR configuration
tasks.named<Jar>("jar") {
    archiveVersion.set("")  // Remove version from jar name
}

// Separate task for backward compatibility JAR copying (configuration cache compatible)
tasks.register<Copy>("copyJarToLib") {
    dependsOn(tasks.named("jar"))
    from(tasks.named<Jar>("jar").map { it.archiveFile })
    into(layout.buildDirectory.dir("lib"))
}

// Custom task to mimic Ant 'lib' target
tasks.register("lib") {
    dependsOn(tasks.named("jar"), tasks.named("copyJarToLib"))
    description = "Build the library (equivalent to Ant lib target)"
    group = "build"
}

// Make build depend on copyJarToLib to maintain backward compatibility
tasks.named("build") {
    dependsOn("copyJarToLib")
}

// Common publishing configuration
configure<PublishingExtension> {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])

            // Project-specific values will be set in project's build.gradle.kts
            // groupId, artifactId, version are inherited from project properties
        }
    }

    repositories {
        maven {
            name = "GCPArtifactRegistry"

            val gcpProjectId = project.findProperty("gcpProjectId") as String? ?: System.getenv("GCP_PROJECT_ID")
            val gcpRegion = project.findProperty("gcpRegion") as String? ?: System.getenv("GCP_REGION")
            val gcpRepository = project.findProperty("gcpRepository") as String? ?: System.getenv("GCP_REPOSITORY")

            if (gcpProjectId != null && gcpRegion != null && gcpRepository != null) {
                url = URI("artifactregistry://${gcpRegion}-maven.pkg.dev/${gcpProjectId}/${gcpRepository}")
                logger.lifecycle("Publishing to GCP Artifact Registry: ${gcpRegion}-maven.pkg.dev/${gcpProjectId}/${gcpRepository}")

                // Explicit credentials configuration
                credentials {
                    username = "_token"
                    password = System.getenv("ARTIFACT_REGISTRY_TOKEN") ?: ""
                }
            } else {
                // Fallback for local builds
                url = URI("file://${layout.buildDirectory.dir("repos/gcp").get().asFile}")
                logger.warn("GCP credentials not set. Publishing to local directory for testing.")
            }
        }
    }
}

// Note: POM configuration should be done in each project's build.gradle.kts
// See the publishing block in common-build.gradle.kts for the base configuration
