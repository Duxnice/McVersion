# Releasing McVersion

The GitHub Actions release workflow builds, tests, creates a GitHub Release, and uploads the shaded plugin JAR whenever a version tag matching `v*` is pushed.

## One-Time Repository Setup

Create an empty GitHub repository without generating a README, license, or `.gitignore`. From the McVersion directory, run:

```powershell
git init
git branch -M main
git remote add origin https://github.com/OWNER/REPOSITORY.git
git add .
git commit -m "Release McVersion 1.0.0"
git push -u origin main
```

Replace `OWNER/REPOSITORY` with the actual GitHub repository.

## Publish Version 1.0.0

After the main branch is pushed:

```powershell
git tag -a v1.0.0 -m "McVersion 1.0.0"
git push origin v1.0.0
```

The `Release McVersion` workflow will:

1. Check out the tagged source.
2. Set up Java 17 and the Maven dependency cache.
3. Run `mvn clean verify`.
4. Confirm `mcversion-plugin/target/McVersion-1.0.0.jar` exists.
5. Create the `McVersion 1.0.0` GitHub Release.
6. Upload the shaded JAR as the release download.

Monitor the run from the repository's **Actions** tab. After it succeeds, verify the JAR in the **Releases** section.

## Publish a Later Version

For example, to publish `1.1.0`:

1. Replace the Maven project version with `1.1.0` in the parent POM and module parent declarations.
2. Update version references in `README.md` and files under `docs/`.
3. Run:

```powershell
mvn clean verify
```

4. Confirm the shaded artifact exists:

```text
mcversion-plugin/target/McVersion-1.1.0.jar
```

5. Commit and push the source:

```powershell
git add .
git commit -m "Release McVersion 1.1.0"
git push origin main
```

6. Create and push the matching tag:

```powershell
git tag -a v1.1.0 -m "McVersion 1.1.0"
git push origin v1.1.0
```

The tag version and Maven version must match. Do not tag `v1.1.0` while the project still builds `McVersion-1.0.0.jar`.

## Manual Release Fallback

If GitHub Actions is unavailable, install and authenticate GitHub CLI, then run:

```powershell
gh auth login
mvn clean verify
gh release create v1.0.0 "mcversion-plugin/target/McVersion-1.0.0.jar" --verify-tag --title "McVersion 1.0.0" --generate-notes
```

Upload `McVersion-1.0.0.jar`, not `original-McVersion-1.0.0.jar`.
