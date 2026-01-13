# Java Shared Library Template

This is a **GitHub repository template** for creating shared Java libraries that automatically publish to **Google Cloud Artifact Registry**.

---

## Prerequisites

Before using this template, ensure you have the following tools installed:

### Required Tools

| Tool | Version | Purpose | Installation |
|------|---------|---------|--------------|
| **Java JDK** | 25 (Eclipse Temurin) | Java runtime and compiler | [Download](https://adoptium.net/) |
| **Gradle** | 9.2.1 (via wrapper) | Build tool | Included via `./gradlew` |
| **Git** | Latest | Version control | [Download](https://git-scm.com/) |

### Tools (for GCP publishing)

| Tool | Version | Purpose | Installation |
|------|---------|---------|--------------|
| **gcloud CLI** | Latest | GCP authentication | [Download](https://cloud.google.com/sdk/docs/install) |

### Verify Installation

```bash
# Check Java version (should show Java 25)
java -version

# Check Gradle version (uses wrapper, no installation needed)
./gradlew --version

# Check Git
git --version

# Optional: Check gcloud CLI
gcloud --version
```

### Technology Stack

This template uses:
- **Java**: 25 (Eclipse Temurin JDK)
- **Gradle**: 9.2.1 (wrapper included)
- **GCP Artifact Registry Plugin**: 2.2.1
- **Dependency Version Plugin**: 0.51.0
- **License Report Plugin**: 2.5

---

## Quick Start

### Step 1: Create Your Repository from This Template

**Option A: Via GitHub Web UI**
1. Click the green **"Use this template"** button (top right)
2. Select **"Create a new repository"**
3. Enter repository name: `shared-<your-library-name>` (e.g., `shared-email-service`)
4. Choose **Private** visibility
5. Click **"Create repository"**

**Option B: Via GitHub CLI**
```bash
gh repo create onlinesales-ai/shared-email-service \
  --template onlinesales-ai/java-shared-lib-template \
  --private \
  --clone

cd shared-email-service
```

### Step 2: Configure Repository Permissions

After creating your repository, you need to configure workflow permissions to allow GitHub Actions to authenticate with GCP using Workload Identity Federation.

#### Via GitHub Web UI (Recommended)

1. **Navigate to Repository Settings**:
   - Go to your repository: `https://github.com/onlinesales-ai/your-repo-name`
   - Click **Settings** (top right)

2. **Configure Actions Permissions**:
   - In the left sidebar, go to **Actions** → **General**
   - Scroll down to **"Workflow permissions"** section

3. **Set Permissions**:
   - Select **"Read and write permissions"**
   - ✅ Check **"Allow GitHub Actions to create and approve pull requests"** (optional, but recommended)
   - Click **"Save"**

#### Via GitHub CLI

```bash
# Set workflow permissions to read-write
gh repo edit onlinesales-ai/your-repo-name \
  --enable-actions \
  --default-workflow-permissions write
```

#### Why This is Required

Setting repository-level permissions to "Read and write" ensures your workflows have:
- ✅ `contents: read` - Read repository contents
- ✅ `contents: write` - Write to repository (if needed for releases, tags, etc.)
- ✅ `id-token: write` - Generate OIDC tokens for Workload Identity Federation

With these permissions configured at the repository level, you **don't need** to explicitly declare them in your workflow files:

```yaml
# ❌ NOT NEEDED when repo permissions are configured
permissions:
  id-token: write
  contents: read
```

The workflow will automatically inherit these permissions from the repository settings.

### Step 3: Configure Your Library (Edit gradle.properties ONLY)

Open `gradle.properties` and update **ONLY these values**:

```properties
# ============================================================
# 🔧 PROJECT CONFIGURATION - EDIT THESE VALUES
# ============================================================

# Project Identification
projectName=email-service
projectVersion=1.0.0
projectGroup=com.sokrati.shared

# JAR Artifact Naming
# Format: shared.<library-name>.mainline
artifactBaseName=shared.emailservice.mainline
JAR_FILE_NAME=shared.emailservice.mainline.jar

# Maven Publishing Metadata
pomName=Email Service Library
pomDescription=Send emails via SendGrid and SMTP
pomUrl=https://github.com/onlinesales-ai/shared-email-service

# SCM (Source Control Management) URLs
scmConnection=scm:git:git://github.com/onlinesales-ai/shared-email-service.git
scmDeveloperConnection=scm:git:ssh://github.com:onlinesales-ai/shared-email-service.git
scmUrl=https://github.com/onlinesales-ai/shared-email-service
```

**Important:** Do NOT edit the "BUILD CONFIGURATION" section at the bottom unless you have a specific reason!

### Step 4: Add Your Dependencies

**Edit `dependencies-3rdparty.gradle.kts`** - Add third-party dependencies:
```kotlin
dependencies {
    // Example: For email service
    add("implementation", "com.sendgrid:sendgrid-java:4.10.2")
    add("implementation", "javax.mail:mail:1.4.7")

    // Add your dependencies here...
}
```

**Edit `dependencies-shared.gradle.kts`** - Add internal shared library dependencies:
```kotlin
dependencies {
    // Example: Use logger library
    add("implementation", "com.sokrati.shared:shared.logger.mainline:7.0.2")
    add("implementation", "com.sokrati.shared:shared.sokratiUtils.mainline:1.0.0")

    // Add your dependencies here...
}
```

### Step 5: Add Your Source Code

```bash
# Create your package structure
mkdir -p src/main/java/com/sokrati/shared/emailservice

# Add your Java files
# Example: src/main/java/com/sokrati/shared/emailservice/EmailService.java
```

### Step 6: Build and Test Locally

```bash
# Build the library
./gradle-wrapper/gradlew clean build

# Run tests
./gradle-wrapper/gradlew test

# View build output
ls -l build/libs/
```

### Step 7: Configure Workload Identity for GitHub Actions

Before you can publish to GCP Artifact Registry via GitHub Actions, you need to set up Workload Identity Federation to allow your GitHub repository to authenticate with GCP.

#### Option A: Via GCP Console

1. **Navigate to IAM & Admin → Workload Identity Federation**:
   - Go to: https://console.cloud.google.com/iam-admin/workload-identity-pools
   - Select your project (e.g., `prj-onlinesales-stag-01` or `prj-onlinesales-prod-01`)

2. **Add GitHub Repository to Workload Identity Pool**:
   - Find your existing workload identity pool (e.g., `github-pool`)
   - Click on the pool name
   - Go to **"Grant Access"** or **"Connected Service Accounts"**
   - Click **"Grant Access"**

3. **Configure the binding**:
   - **Service Account**: Select the service account used for artifact registry (e.g., `github-actions@PROJECT_ID.iam.gserviceaccount.com`)
   - **Attribute Name**: `attribute.repository`
   - **Attribute Value**: `onlinesales-ai/YOUR-REPO-NAME` (e.g., `onlinesales-ai/shared-email-service`)
   - Click **"Save"**

#### Option B: Via gcloud Command (Recommended)

```bash
# Set your variables
export PROJECT_ID="prj-onlinesales-stag-01"  # or prod
export REPO_NAME="shared-email-service"      # Your repository name
export POOL_NAME="github-pool"               # Your workload identity pool name
export PROVIDER_NAME="github-provider"       # Your workload identity provider name
export SERVICE_ACCOUNT="github-actions@${PROJECT_ID}.iam.gserviceaccount.com"

# Add the repository to workload identity pool
gcloud iam service-accounts add-iam-policy-binding "${SERVICE_ACCOUNT}" \
  --project="${PROJECT_ID}" \
  --role="roles/iam.workloadIdentityUser" \
  --member="principalSet://iam.googleapis.com/projects/$(gcloud projects describe ${PROJECT_ID} --format='value(projectNumber)')/locations/global/workloadIdentityPools/${POOL_NAME}/attribute.repository/onlinesales-ai/${REPO_NAME}"

# Verify the binding
gcloud iam service-accounts get-iam-policy "${SERVICE_ACCOUNT}" \
  --project="${PROJECT_ID}" \
  --format=json
```

#### What This Does

Workload Identity Federation allows GitHub Actions to authenticate to GCP without using service account keys. It:
- ✅ Eliminates the need to store GCP credentials in GitHub Secrets
- ✅ Provides fine-grained access control per repository
- ✅ Follows GCP security best practices
- ✅ Automatically rotates credentials

#### Repeat for Both Environments

You need to configure workload identity for **both staging and production**:

1. **Staging**: `prj-onlinesales-stag-01`
2. **Production**: `prj-onlinesales-prod-01`

Run the commands above for each project, changing the `PROJECT_ID` variable accordingly.

### Step 8: Push and Publish

```bash
git add .
git commit -m "Initial commit: Email service library"

# Push to stage branch for staging
git push origin stage

# GitHub Actions automatically builds and publishes to staging!
```

---

## What You SHOULD Edit

### ✅ Files to Edit:

| File | What to Change |
|------|----------------|
| **gradle.properties** | All project configuration (name, version, URLs) |
| **dependencies-3rdparty.gradle.kts** | Your third-party dependencies |
| **dependencies-shared.gradle.kts** | Your shared library dependencies |
| **src/** | Your source code |
| **README.md** | Documentation for your library |

### 🚫 Files You SHOULD NOT Edit:

| File | Why Not |
|------|---------|
| **build.gradle.kts** | Generic - reads from gradle.properties |
| **settings.gradle.kts** | Generic - reads from gradle.properties |
| **.github/workflows/** | Generic - works for all libraries |

---

## Running Locally

### Option 1: Without Shared Library Dependencies (No GCP Auth Needed)

If your library **ONLY uses third-party dependencies** (no internal shared libs):

```bash
# Build without GCP authentication
./gradle-wrapper/gradlew clean build

# This works because third-party deps come from Maven Central
```

### Option 2: With Shared Library Dependencies (GCP Auth Required)

If your library **uses internal shared libraries**, you need GCP authentication:

#### Setup GCP Authentication:

**Method 1: Using gcloud CLI (Recommended for Local Development)**

1. **Install gcloud CLI**:
   ```bash
   brew install --cask google-cloud-sdk  # macOS
   ```

2. **Authenticate**:
   ```bash
   gcloud auth application-default login
   gcloud config set project prj-onlinesales-stag-01
   ```

3. **Set environment variables and build**:
   ```bash
   export GCP_PROJECT_ID="prj-onlinesales-stag-01"
   export GCP_REGION="asia-south1"
   export GCP_REPOSITORY="os-java-packages"
   export ARTIFACT_REGISTRY_TOKEN=$(gcloud auth print-access-token)

   ./gradle-wrapper/gradlew clean build
   ```

**Method 2: Using Service Account Key**

1. **Download service account key** from GCP Console:
   - Go to: https://console.cloud.google.com/iam-admin/serviceaccounts
   - Select project: `prj-onlinesales-stag-01` (or prod)
   - Create/download JSON key file

2. **Set environment variables**:
   ```bash
   export GOOGLE_APPLICATION_CREDENTIALS="/path/to/service-account-key.json"
   export GCP_PROJECT_ID="prj-onlinesales-stag-01"
   export GCP_REGION="asia-south1"
   export GCP_REPOSITORY="os-java-packages"
   export ARTIFACT_REGISTRY_TOKEN=$(gcloud auth print-access-token)
   ```

3. **Build with shared dependencies**:
   ```bash
   ./gradle-wrapper/gradlew clean build
   ```

### Common Build Commands

```bash
# Clean build
./gradle-wrapper/gradlew clean build

# Build without tests (faster)
./gradle-wrapper/gradlew clean build -x test

# Run only tests
./gradle-wrapper/gradlew test

# View dependencies
./gradle-wrapper/gradlew dependencies

# Publish to local Maven repo (for testing)
./gradle-wrapper/gradlew publishToMavenLocal

# Generate dependency report
./gradle-wrapper/gradlew generateLicenseReport
# View report at: build/reports/dependency-license/index.html
```

---

## Branch Strategy and Publishing

### Branch → Environment Mapping

| Branch | Publishes To | Use For |
|--------|-------------|---------|
| `stage` | **Staging** Artifact Registry | Pre-production validation |
| `release` | **Production** Artifact Registry | Production releases |

### Publishing Workflow

1. **Pre-Production** (push to `stage`):
   ```bash
   git checkout stage
   git merge <branch>
   git push origin stage
   ```
   → GitHub Actions publishes to **staging**

2. **Production** (push to `release`):
   ```bash
   git checkout release
   git merge stage
   git push origin release
   ```
   → GitHub Actions publishes to **production**

### Versioning Strategy

Update version in `gradle.properties`:

```properties
# For patch release (bug fixes)
projectVersion=1.0.1

# For minor release (new features, backward compatible)
projectVersion=1.1.0

# For major release (breaking changes)
projectVersion=2.0.0
```

**⚠️ IMPORTANT:** The reusable workflow prevents version-only changes. You **must** have actual code changes along with version bumps.

Then commit and push to appropriate branch.

---

## GitHub Repository Configuration

### Required Environments

Configure two environments in: `Settings → Environments`

**Environment: `stage`**

Add these variables:
| Variable Name | Example Value | Description |
|---------------|---------------|-------------|
| `PROJECT_ID` | `prj-onlinesales-stag-01` | Staging GCP project ID |
| `PROJECT_NUMBER` | `123456789012` | Staging project number |
| `GCP_REGION` | `asia-south1` | Staging region |
| `GCP_REPOSITORY` | `os-java-packages` | Staging repository name |

**Environment: `prod`**

Add these variables:
| Variable Name | Example Value | Description |
|---------------|---------------|-------------|
| `PROJECT_ID` | `prj-onlinesales-prod-01` | Production GCP project ID |
| `PROJECT_NUMBER` | `987654321098` | Production project number |
| `GCP_REGION` | `asia-south1` | Production region |
| `GCP_REPOSITORY` | `os-java-packages` | Production repository name |

**How to find these values:**
```bash
# Get GCP Project ID
gcloud config get-value project

# Get GCP Project Number
gcloud projects describe YOUR_PROJECT_ID --format="value(projectNumber)"

# List Artifact Registry repositories
gcloud artifacts repositories list --location=asia-south1
```

---

## Project Structure

```
your-library/
├── .github/
│   └── workflows/
│       └── build-and-publish.yml       # 🚫 DO NOT EDIT - Generic CI/CD
│
├── gradle-wrapper/                     # Gradle wrapper (common build logic)
│   ├── common-build.gradle.kts        # Shared build configuration
│   ├── gradlew                        # Gradle wrapper script (Unix/macOS)
│   └── gradle/
│       └── wrapper/                   # Gradle wrapper core files
│           ├── gradle-wrapper.jar     # Gradle wrapper executable (downloads & runs Gradle)
│           └── gradle-wrapper.properties  # Gradle distribution configuration (version, URLs)
│
├── libs/                              # Local JAR dependencies (if needed)
│   └── README.md
│
├── src/
│   ├── main/
│   │   ├── java/                      # ✅ ADD YOUR CODE HERE
│   │   └── resources/                 # ✅ ADD RESOURCES HERE
│   └── test/
│       └── java/                      # ✅ ADD TESTS HERE
│
├── .gitignore
├── build.gradle.kts                   # 🚫 DO NOT EDIT - Reads from gradle.properties(edit during plugin update)
├── dependencies-3rdparty.gradle.kts   # ✅ EDIT - Add 3rd party deps
├── dependencies-shared.gradle.kts     # ✅ EDIT - Add shared lib deps
├── gradle.properties                  # ✅ EDIT - Project configuration
├── LICENSE
├── README.md                          # ✅ EDIT - Document your library
└── settings.gradle.kts                # 🚫 DO NOT EDIT - Reads from gradle.properties
```

---

## Troubleshooting

### Problem: Build fails with "Could not resolve shared library dependency"

**Cause:** Missing GCP authentication

**Solution:** Set up GCP authentication (see "Running Locally" section above)

```bash
export GCP_PROJECT_ID="prj-onlinesales-stag-01"
export GCP_REGION="asia-south1"
export GCP_REPOSITORY="os-java-packages"
export ARTIFACT_REGISTRY_TOKEN=$(gcloud auth print-access-token)
./gradle-wrapper/gradlew clean build
```

### Problem: Published library version not found in Artifact Registry

**Cause:** Pushed to wrong branch (e.g., `main` instead of `stage` or `release`)

**Solution:** Push to correct branch

```bash
git checkout stage
git push origin stage
```

### Problem: Workflow fails with "Only version changed without code changes"

**Cause:** The reusable workflow prevents publishing new versions without actual code changes

**This is intentional!** The workflow ensures you don't accidentally publish a new version with only a version bump and no actual changes.

**Solution:** Make actual code changes along with your version bump, or if you really need to publish with only version changes, you must update the code in a meaningful way.

### Problem: Build fails with "Package name mismatch"

**Cause:** `gradle.properties` not updated correctly

**Solution:** Verify all properties in `gradle.properties` are updated:
- `projectName`
- `artifactBaseName`
- `JAR_FILE_NAME`
- All `pom*` properties
- All `scm*` properties

---

## Best Practices

### 1. Naming Conventions

```
Repository name:    shared-<library-name>
Example:            shared-email-service

Artifact name:      shared.<library-name>.mainline
Example:            shared.emailservice.mainline

JAR file:           shared.<library-name>.mainline.jar
Example:            shared.emailservice.mainline.jar

Package structure:  com.sokrati.shared.<library-name>
Example:            com.sokrati.shared.emailservice
```

### 2. Versioning

Follow **Semantic Versioning** (SemVer):
- **MAJOR.MINOR.PATCH** (e.g., `1.2.3`)
- **MAJOR**: Breaking changes
- **MINOR**: New features (backward compatible)
- **PATCH**: Bug fixes (backward compatible)

### 3. Documentation

Always update `README.md` in your library with:
- What the library does
- How to use it (with code examples)
- API documentation
- Dependencies required

### 4. Testing

Write comprehensive tests:
```bash
src/test/java/com/sokrati/shared/<your-library>/
├── <YourClass>Test.java
└── integration/
    └── <YourIntegration>Test.java
```

Run tests before pushing:
```bash
./gradle-wrapper/gradlew test
```

### 5. Dependency Management

- **Prefer specific versions** over version ranges
  ```kotlin
  ✅ add("implementation", "com.google.guava:guava:32.1.3-jre")
  ❌ add("implementation", "com.google.guava:guava:32.+")
  ```

- **Document why** you're using each dependency
  ```kotlin
  // Jackson for JSON serialization (required by SendGrid SDK)
  add("implementation", "com.fasterxml.jackson.core:jackson-databind:2.16.0")
  ```

---

## CI/CD Workflow

This template uses a **reusable workflow** from `onlinesales-ai/reusable-workflows` repository.

### How It Works

The workflow automatically:
1. ✅ Extracts version from `gradle.properties`
2. ✅ Checks if version already exists in GCP Artifact Registry
3. ✅ Validates that version bumps include actual code changes
4. ✅ Selects correct environment (staging/production) based on branch
5. ✅ Builds and tests your library
6. ✅ Publishes to GCP Artifact Registry
7. ✅ Verifies successful publication

### Workflow Triggers

- **Push to `stage` branch** → Builds and publishes to **staging**
- **Push to `release` branch** → Builds and publishes to **production**

### Benefits of Reusable Workflow

- ✅ **Consistency**: All shared libraries use the same tested workflow
- ✅ **Maintainability**: Updates to build logic happen in one place
- ✅ **Simplicity**: Your workflow file is ~40 lines instead of ~400 lines
- ✅ **Features**: Automatic version checking, duplicate prevention, validation

---

## Additional Resources

- **Gradle Documentation**: https://docs.gradle.org/
- **Google Artifact Registry**: https://cloud.google.com/artifact-registry/docs
- **Java 25 Documentation**: https://docs.oracle.com/en/java/javase/25/
- **GitHub Actions**: https://docs.github.com/en/actions
- **Semantic Versioning**: https://semver.org/

---

## Support

For questions or issues:
1. Check this README first
2. Check the `libs/README.md` for local JAR dependencies
3. Review existing shared libraries for examples (e.g., `logger_frigga`)
4. Contact the infrastructure team

---

## License

Copyright (c) 2024 OnlineSales.ai

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE) file for details.

---

**Template Version:** 2.0.0
**Last Updated:** 2024-12-19
**Maintained By:** Infrastructure Team
