// ============================================================
// 🔧 SHARED LIBRARY DEPENDENCIES - ADD YOUR DEPENDENCIES HERE
// ============================================================
//
// Add internal shared library dependencies from Google Artifact Registry.
// These are libraries published by other teams within OnlineSales.ai.
//
// Format: implementation("com.sokrati.shared:<library-name>:<version>")
// Examples are provided below - uncomment and modify as needed.

repositories {                                                                                                                                                        
    // GCP Artifact Registry for shared library dependencies                                                                                                          
    val gcpProjectId = project.findProperty("gcpProjectId") as String? ?: System.getenv("GCP_PROJECT_ID")                                                             
    val gcpRegion = project.findProperty("gcpRegion") as String? ?: System.getenv("GCP_REGION")                                                                       
    val gcpRepository = project.findProperty("gcpRepository") as String? ?: System.getenv("GCP_REPOSITORY")
    val artifactRegistryToken = System.getenv("ARTIFACT_REGISTRY_TOKEN")
                                                                                                                                                                        
    if (gcpProjectId != null && gcpRegion != null && gcpRepository != null && artifactRegistryToken != null) {
        maven {
            url = uri("artifactregistry://${gcpRegion}-maven.pkg.dev/${gcpProjectId}/${gcpRepository}")
            credentials {
                username = "_token"
                password = artifactRegistryToken
            }
        }
    }                                                                                                                                                                 
}

dependencies {
    // ========== Common Shared Libraries (Examples - Uncomment if needed) ==========

    // Logger Library
    // add("implementation", "com.sokrati.shared:shared.logger.mainline:7.0.0")

    // Utilities Library
    // add("implementation", "com.sokrati.shared:shared.sokratiUtils.mainline:1.0.0")

    // Database Library
    // add("implementation", "com.sokrati.shared:shared.dblib.mainline:7.0.0")

    // REST Communication
    // add("implementation", "com.sokrati.shared:shared.restCommunicator.mainline:4.0.0")
    // add("implementation", "com.sokrati.shared:shared.restObjects.mainline:1.0.0")
    // add("implementation", "com.sokrati.shared:shared.restAccessor.mainline:1.0.0")

    // Caching Libraries
    // add("implementation", "com.sokrati.shared:shared.cacheLib.mainline:1.0.0")
    // add("implementation", "com.sokrati.shared:shared.distributedCache.mainline:1.0.0")
    // add("implementation", "com.sokrati.shared:shared.lib.sokratiCache.mainline:1.0.0")

    // Metrics and Logging
    // add("implementation", "com.sokrati.shared:shared.metricLogger.mainline:1.0.0")
    // add("implementation", "com.sokrati.shared:shared.statsLogger.mainline:1.0.0")
    // add("implementation", "com.sokrati.shared:shared.statsLoggingClient.mainline:1.0.0")

    // HTTP Request Library
    // add("implementation", "com.sokrati.shared:shared.httpRequest.mainline:1.0.0")

    // Sharding Client
    // add("implementation", "com.sokrati.shared:shared.lib.shardingClient.mainline:2.0.0")

    // Infrastructure Libraries
    // add("implementation", "com.sokrati.infrastructure:infrastructure.shared.hadesObjects.mainline:1.0.0")
    // add("implementation", "com.sokrati.infrastructure:infrastructure.shared.hadesClients.mainline:1.0.0")

    // Data Sync Configuration
    // add("implementation", "com.sokrati.datasync:datasync.shared.config.mainline:1.0.0")

    // ========== YOUR SHARED DEPENDENCIES BELOW ==========
    // Add your project-specific shared library dependencies here
    // Example:
    // add("implementation", "your.group:artifact:version")
}
