import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
}

val appName = "Admin Panel"
val packageName = "dev.meloda.shelt.web.admin.panel"
val packageVersionName = "1.0.23"

dependencies {
    implementation(project(":shared"))

    implementation(libs.compose.ui)

    implementation(libs.kotlinx.coroutines.swing)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.appdirs)
    implementation(libs.kstore.file)
    implementation(libs.rebugger)

    implementation(libs.compose.ui.tooling.preview)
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

tasks.register<Exec>("packageAppImage") {
    group = "distribution"
    description = "Build Linux AppImage"

    dependsOn("createDistributable")

    environment("APP_NAME", "Admin Panel")
    environment("APP_ID", packageName)
    environment("APP_VERSION", packageVersionName)
    environment("APP_MODULE_DIR", project.projectDir.absolutePath)
    environment(
        "APP_ICON",
        project.file("src/main/resources/icon.png").absolutePath
    )

    commandLine(
        "bash",
        rootProject.file("scripts/build-appimage.sh").absolutePath
    )
}

tasks.register<Tar>("packageTarGzPortable") {
    group = "distribution"
    description = "Build Linux portable TAR.GZ"

    dependsOn("createDistributable")

    from(portableSourceDir)

    compression = Compression.GZIP
    archiveFileName.set(
        "$appName-$packageVersionName-linux-x64-portable.tar.gz"
    )
    destinationDirectory.set(
        layout.buildDirectory.dir("compose/binaries/main/tarPortable")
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
