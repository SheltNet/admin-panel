# VPN Admin (Compose Multiplatform)

Minimal admin panel skeleton using **Compose UI**.

## Features (MVP)

- Navigation rail (Dashboard, Users, Nodes, Invites, Settings)
- Compose Material3 layout
- Ktor (wasm) client stub + JSON serialization
- LocalStorage-based bearer token (Settings)
- Build/run via Gradle

## Prerequisites

- JDK 21+
- Gradle 8.7+ (or use `./gradlew` if you add wrapper)
- NodeJS (recommended) for faster dev server

### Desktop

Run the desktop application:

```bash
./gradlew :composeApp:run[network](composeApp/src/wasmJsMain/kotlin/dev/meloda/shelt/web/admin/panel/network)
```

Run the desktop application with hot reload

```bash
./gradlew :composeApp:hotRunJvm
```

Run desktop UI tests:

```bash
./gradlew :composeApp:jvmTest
```

### Web

Run dev wasm

```bash
./gradlew composeApp:wasmJsBrowserDevelopmentRun
```

Run dev js

```bash
./gradlew composeApp:jsBrowserDevelopmentRun
```

Run wasm tests

```bash
./gradlew :composeApp:wasmJsBrowserTest
```

Run js tests

```bash
./gradlew :composeApp:jsBrowserTest
```

It will start a dev server and open the app.  
For production build:

Run wasm production

```bash
./gradlew :composeApp:wasmJsBrowserDistribution
# output: build/dist/wasmJs/productionExecutable
```

Run js production

```bash
./gradlew :composeApp:jsBrowserDistribution
```

## Configure

Open **Settings** screen and set:

- API Base URL (e.g. `https://api.example.com`)
- Admin Bearer Token

These are stored in LocalStorage keys:

- `vpn.admin.apiBase`
- `vpn.admin.token`

## Notes

- Make sure your backend enables CORS for the panel's origin.
- Replace placeholder endpoints with your real admin API.
