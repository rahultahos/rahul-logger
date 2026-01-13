# Local JAR Dependencies

This directory is for **local JAR files** that are not available in Maven Central or Google Artifact Registry.

## When to Use This Directory

✅ **Use this folder when:**
- You have proprietary JARs not published to any repository
- You have legacy JARs that can't be found in Maven Central
- You need to temporarily include a JAR file during development

❌ **Do NOT use this folder for:**
- Dependencies available in Maven Central (use `dependencies-3rdparty.gradle.kts`)
- Internal shared libraries (use `dependencies-shared.gradle.kts`)

## How to Add Local JAR Files

1. **Place JAR file in this directory:**
   ```bash
   cp /path/to/your/library.jar libs/
   ```

2. **Update `dependencies-3rdparty.gradle.kts`:**
   ```kotlin
   dependencies {
       // Local JAR files
       implementation(files("libs/your-library.jar"))
   }
   ```

3. **Commit the JAR file (if needed):**
   ```bash
   git add libs/your-library.jar
   git commit -m "Add local JAR dependency: your-library.jar"
   ```

## Git Ignore

By default, `.gitignore` excludes `*.jar` files in this directory to prevent accidentally committing large binaries. If you need to commit a JAR file, use `git add -f`:

```bash
git add -f libs/your-library.jar
```

## Best Practice

Whenever possible, prefer:
1. **Maven Central** dependencies
2. **Google Artifact Registry** (internal shared libraries)
3. **Local JARs** (only as last resort)

If you're using local JARs long-term, consider publishing them to Google Artifact Registry instead.
