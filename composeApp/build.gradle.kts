import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.*

plugins {
    alias(libs.plugins.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose)
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlinx.serialization)
}

compose.resources {
    nameOfResClass = "R"
}

val appName = "Admin Panel"
val packageName = "dev.meloda.shelt.web.admin.panel"
val packageVersionName = "1.0.23"

val properties = Properties()
val localPropertiesFile = file("$rootDir/local.properties")
if (localPropertiesFile.exists()) {
    localPropertiesFile.inputStream().let(properties::load)
}

val includeWeb = properties.getProperty("include_web", "true").toBoolean()

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }

    jvm()

    if (includeWeb) {
        js {
            browser()
            binaries.executable()
        }

        @OptIn(ExperimentalWasmDsl::class)
        wasmJs {
            browser()
            binaries.executable()
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.bundles.compose)

            implementation(libs.coil)
            implementation(libs.coil.network.ktor)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.ktor.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.kotlinx.serialization.json)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.haze)
            implementation(libs.haze.materials)
            implementation(libs.kstore)
            implementation(libs.napier)
            implementation(libs.kotlinx.datetime)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }

        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)

            implementation(libs.kotlinx.coroutines.swing)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.appdirs)
            implementation(libs.kstore.file)
            implementation(libs.rebugger)
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)

            implementation(libs.compose.ui.tooling)

            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.kstore.file)
            implementation(libs.appdirs)
            implementation(libs.rebugger)
        }

        if (includeWeb) {
            webMain.dependencies {
                implementation(libs.kstore.storage)
                implementation(libs.ktor.client.js)
            }
        }
    }
}

compose.desktop {
    application {
        mainClass = "$packageName.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = appName
            packageVersion = packageVersionName

            windows {
                shortcut = true
            }

            linux {
                shortcut = true
            }

            macOS {
                bundleID = packageName
            }
        }
    }
}

tasks.register<Exec>("packageAppImageFully") {
    group = "distribution"
    description = "Build Linux AppImage"

    dependsOn("createDistributable")

    environment("APP_NAME", "Admin Panel")
    environment("APP_ID", packageName)
    environment("APP_VERSION", packageVersionName)
    environment("APP_MODULE_DIR", project.projectDir.absolutePath)
    environment(
        "APP_ICON",
        project.file("src/jvmMain/resources/icon.png").absolutePath
    )

    commandLine(
        "bash",
        rootProject.file("scripts/build-appimage.sh").absolutePath
    )
}

val portableSourceDir =
    layout.buildDirectory.dir("compose/binaries/main/app")

val portableOutputDir =
    layout.buildDirectory.dir("compose/binaries/main/exePortable")

val portableArchiveName =
    "$appName-$packageVersionName-windows-x64-portable.zip"

tasks.register<Zip>("packageExePortable") {
    group = "distribution"
    description = "Build Windows portable ZIP"

    dependsOn("createDistributable")

    from(portableSourceDir)

    archiveFileName.set(portableArchiveName)
    destinationDirectory.set(portableOutputDir)
}

android {
    namespace = packageName
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        targetSdk = 36

        applicationId = packageName
        versionCode = 1
        versionName = "1.0.0"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
        jniLibs {
            keepDebugSymbols += "**/libandroidx.graphics.path.so"
        }
    }

    signingConfigs {
        create("release") {
            val keystoreProperties = Properties()
            val keystorePropertiesFile = file("src/androidMain/keystore/keystore.properties")

            storeFile = file("src/androidMain/keystore/keystore.jks")

            if (keystorePropertiesFile.exists()) {
                keystorePropertiesFile.inputStream().let(keystoreProperties::load)
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            } else {
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("RELEASE_SIGN_KEY_ALIAS")
                keyPassword = System.getenv("RELEASE_SIGN_KEY_PASSWORD")
            }
        }

        create("debugSigning") {
            initWith(getByName("release"))
        }
    }

    buildTypes {
        named("debug") {
            signingConfig = signingConfigs.getByName("debugSigning")
        }
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")

            isMinifyEnabled = true
            isShrinkResources = true

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

kotlin {
    compilerOptions.freeCompilerArgs.addAll(
        "-opt-in=kotlin.RequiresOptIn",
        "-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi",
        "-opt-in=kotlinx.coroutines.FlowPreview",
        "-Xexpect-actual-classes"
    )
}
