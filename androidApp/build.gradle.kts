import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

val packageName = "dev.meloda.shelt.web.admin.panel"
val packageVersionCode = 1
val packageVersionName = "1.0.23"

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_21
    }
}

dependencies {
    implementation(project(":shared"))

    implementation(libs.androidx.activity.compose)

    implementation(libs.appdirs)

    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
}

android {
    namespace = "$packageName.android"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }

    defaultConfig {
        applicationId = packageName
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = packageVersionCode
        versionName = packageVersionName
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    val keystoreDir = file(
        "${System.getProperty("user.home")}/.android/keystores/shelt-admin-panel"
    )

    val properties = Properties()
    val propertiesFile = keystoreDir.resolve("keystore.properties")

    if (propertiesFile.isFile) {
        propertiesFile.inputStream().use(properties::load)
    }

    val ciKeystoreFile = System.getenv("ANDROID_KEYSTORE_FILE")

    val keystoreFile = ciKeystoreFile
        ?.let { file(it) }
        ?: keystoreDir.resolve("keystore.p12")

    val password = if (ciKeystoreFile != null) {
        System.getenv("ANDROID_KEYSTORE_PASSWORD")
    } else {
        properties.getProperty("storePassword")
    }

    val hasReleaseSigning = keystoreFile.isFile && !password.isNullOrBlank()

    check(ciKeystoreFile == null || hasReleaseSigning) {
        "Invalid CI signing configuration"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = keystoreFile
                storeType = "PKCS12"
                storePassword = password
                keyPassword = password
                keyAlias = "release"
            }
        }
    }

    val appSigningConfig = signingConfigs.getByName(
        if (hasReleaseSigning) "release" else "debug"
    )

    buildTypes {
        debug {
            signingConfig = appSigningConfig
        }

        release {
            signingConfig = appSigningConfig

            isDebuggable = false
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
    buildFeatures {
        compose = true
    }
}
