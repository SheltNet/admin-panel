# SheltNet Admin Panel

A cross-platform administration client for SheltNet, built with Kotlin and Compose Multiplatform.

## Features

- User, node and invite management
- Node deployment and configuration
- Configurable backend URL and API key
- Light, dark and system themes

## Tech Stack

Kotlin Multiplatform, Compose Multiplatform, Material 3, Ktor, Koin, Coroutines, Kotlinx Serialization and KStore.

## Project Structure

| Module | Description |
|---|---|
| `shared` | Shared UI, application logic and networking |
| `androidApp` | Android application |
| `desktopApp` | Linux, Windows and macOS application |
| `webApp` | WebAssembly and JavaScript application |

## Requirements

- JDK 21
- Android SDK 37.1 for Android builds
- Chromium for browser tests
- Docker for container builds (optional)

Gradle, Node.js and Yarn are managed by the project's build toolchain.

## Getting Started

Launch the application, open **Settings**, and configure the backend URL and API key.

### Android

```bash
# Install debug
./gradlew :androidApp:installDebug

# Build APK and AAB
./gradlew :androidApp:assembleRelease :androidApp:bundleRelease
```

### Desktop

```bash
# Run
./gradlew :desktopApp:run

# Build native installer (DEB, MSI or DMG)
./gradlew :desktopApp:packageDistributionForCurrentOS

# Linux AppImage
./gradlew :desktopApp:packageAppImage

# Windows portable ZIP
./gradlew :desktopApp:packageExePortable
```

### Web

```bash
# Development
./gradlew :webApp:wasmJsBrowserDevelopmentRun
./gradlew :webApp:jsBrowserDevelopmentRun

# Production
./gradlew :webApp:wasmJsBrowserDistribution
./gradlew :webApp:jsBrowserDistribution
./gradlew :webApp:composeCompatibilityBrowserDistribution
```

The compatibility distribution includes WebAssembly and a JavaScript fallback.

## Docker

Start using the prebuilt container image:

```bash
docker compose pull
docker compose up -d --no-build
```

Alternatively, build the image from source:

```bash
docker compose up -d --build
```

Open [localhost:8080](http://localhost:8080) and configure the backend connection in **Settings**.

Optional environment variables:

| Variable | Default |
|---|---|
| `ADMIN_PANEL_IMAGE` | `gitea.mlgt.ru/sheltnet/admin-panel:latest` |
| `ADMIN_PANEL_PORT` | `8080` |

The image reference can point to any compatible container registry or a local image. The container serves the WebAssembly application with a JavaScript fallback using Nginx.

Stop the container with `docker compose down`.

## Tests

```bash
./gradlew :shared:jvmTest
./gradlew :shared:jsBrowserTest
./gradlew :shared:wasmJsBrowserTest
```

## Android Signing

Both debug and release builds use the release keystore when available. Otherwise, they fall back to the default Android debug keystore.

Optional local signing configuration:

```text
~/.android/keystores/shelt-admin-panel/
├── keystore.p12
└── keystore.properties
```

`keystore.properties`:

```properties
storePassword=<password>
```

The keystore uses PKCS12, alias `release`, and matching store and key passwords.

## CI/CD

Build workflows for Android, desktop and web are available in `.gitea/workflows/` and `.github/workflows/`.

Android, Linux, Windows, Web and Docker builds have been verified. macOS builds and GitHub Actions validation are pending.

Android release signing requires the following CI secrets:

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`

Signing keys and credentials must never be committed to the repository.
