import java.io.ByteArrayOutputStream
import java.util.Properties
import javax.inject.Inject

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Release signing comes from keystore.properties in the repo root (git-ignored) or from
// ONN_KEYSTORE_FILE / ONN_KEYSTORE_PASSWORD / ONN_KEY_ALIAS / ONN_KEY_PASSWORD, which win.
// Without them, release builds are produced unsigned, so a fresh clone still builds.
val releaseSigning: Map<String, String>? = run {
    val props = Properties()
    val file = rootProject.file("keystore.properties")
    if (file.isFile) file.inputStream().use(props::load)
    fun value(key: String, env: String): String? =
        System.getenv(env)?.takeIf { it.isNotBlank() } ?: props.getProperty(key)?.takeIf { it.isNotBlank() }
    val values = mapOf(
        "storeFile" to value("storeFile", "ONN_KEYSTORE_FILE"),
        "storePassword" to value("storePassword", "ONN_KEYSTORE_PASSWORD"),
        "keyAlias" to value("keyAlias", "ONN_KEY_ALIAS"),
        "keyPassword" to value("keyPassword", "ONN_KEY_PASSWORD"),
    )
    if (values.values.all { it != null }) values.mapValues { it.value!! } else null
}

android {
    namespace = "com.joe2w1.onnlauncher"
    // Current AndroidX (Compose 1.13, core 1.20) requires compiling against API 37.1.
    // targetSdk stays at 36, so runtime behavior is unchanged.
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.joe2w1.onnlauncher"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    signingConfigs {
        if (releaseSigning != null) {
            create("release") {
                storeFile = file(releaseSigning.getValue("storeFile"))
                storePassword = releaseSigning.getValue("storePassword")
                keyAlias = releaseSigning.getValue("keyAlias")
                keyPassword = releaseSigning.getValue("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            // Installs next to the release build instead of replacing it.
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            signingConfig = signingConfigs.findByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel)
    implementation(libs.androidx.datastore.preferences)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.tv.material)

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}

// ---------------------------------------------------------------------------------------------
// EchoStreamTV companion APK (opt-in). Never wired into assembleDebug/build, so normal builds
// stay offline-capable and the private APK never ends up in this public repo's outputs.
//
//   ./gradlew fetchEchoStreamTV      download latest release APK into companion/ (git-ignored)
//   ./gradlew installEchoStreamTV    adb-install the APK already in companion/
//   ./gradlew installAllDebug        fetch + install EchoStreamTV, then install the launcher
//
// Options: -Pechostream.tag=v1.7.1 (default: latest release), -Pechostream.repo=owner/name.
// Requires the GitHub CLI (`gh auth login`) with access to the EchoStreamTV repo.
// ---------------------------------------------------------------------------------------------

abstract class FetchCompanionApkTask : DefaultTask() {
    @get:Input abstract val repo: Property<String>
    @get:Input abstract val tag: Property<String>
    @get:Input abstract val assetPattern: Property<String>
    @get:Input abstract val expectedPackage: Property<String>
    @get:Internal abstract val outputDir: DirectoryProperty
    @get:Internal abstract val aapt2: RegularFileProperty
    @get:Inject abstract val execOps: ExecOperations

    init {
        outputs.upToDateWhen { false } // "latest" can change at any time
    }

    @TaskAction
    fun fetch() {
        val dir = outputDir.get().asFile.apply { mkdirs() }
        dir.listFiles { f -> f.extension == "apk" }?.forEach { it.delete() }

        val args = mutableListOf("gh", "release", "download")
        tag.get().takeIf { it.isNotBlank() }?.let { args += it }
        args += listOf("--repo", repo.get(), "--pattern", assetPattern.get(), "--dir", dir.absolutePath, "--clobber")
        val result = execOps.exec {
            commandLine(args)
            isIgnoreExitValue = true
        }
        if (result.exitValue != 0) {
            throw GradleException(
                "gh release download failed (exit ${result.exitValue}). Check that the GitHub CLI is " +
                    "installed, `gh auth status` is logged in, and you can access ${repo.get()}."
            )
        }

        val apk = dir.listFiles { f -> f.extension == "apk" }?.singleOrNull()
            ?: throw GradleException("Expected exactly one '${assetPattern.get()}' asset in the release.")

        val badging = ByteArrayOutputStream()
        execOps.exec {
            commandLine(aapt2.get().asFile.absolutePath, "dump", "badging", apk.absolutePath)
            standardOutput = badging
        }
        val text = badging.toString(Charsets.UTF_8)
        val pkg = Regex("package: name='([^']+)'").find(text)?.groupValues?.get(1)
        val version = Regex("versionName='([^']*)'").find(text)?.groupValues?.get(1)
        if (pkg != expectedPackage.get()) {
            apk.delete()
            throw GradleException("Downloaded APK has package '$pkg', expected '${expectedPackage.get()}'. Deleted it.")
        }
        logger.lifecycle("EchoStreamTV $version ($pkg) -> ${apk.relativeTo(dir.parentFile)}")
    }
}

abstract class InstallCompanionApkTask : DefaultTask() {
    @get:Internal abstract val apkDir: DirectoryProperty
    @get:Internal abstract val adb: RegularFileProperty
    @get:Inject abstract val execOps: ExecOperations

    @TaskAction
    fun install() {
        val apk = apkDir.get().asFile.listFiles { f -> f.extension == "apk" }?.singleOrNull()
            ?: throw GradleException("No EchoStreamTV APK in companion/. Run ./gradlew fetchEchoStreamTV first.")

        val out = ByteArrayOutputStream()
        val result = execOps.exec {
            // Honors ANDROID_SERIAL when several devices are connected.
            commandLine(adb.get().asFile.absolutePath, "install", "-r", apk.absolutePath)
            standardOutput = out
            errorOutput = out
            isIgnoreExitValue = true
        }
        val text = out.toString(Charsets.UTF_8).trim()
        if (result.exitValue != 0 || "Failure" in text) {
            val hint = when {
                "UPDATE_INCOMPATIBLE" in text ->
                    "\nThe installed EchoStreamTV is signed with a different key. Uninstall it first:" +
                        "\n  adb uninstall com.echostream.tv   (this clears its data)"
                "no devices" in text || "device offline" in text ->
                    "\nNo device connected. Run: adb connect <tv-ip>:5555"
                else -> ""
            }
            throw GradleException("adb install failed:\n$text$hint")
        }
        logger.lifecycle("Installed ${apk.name}: $text")
    }
}

val companionDir = rootProject.layout.projectDirectory.dir("companion")
val isWindows = System.getProperty("os.name").startsWith("Windows", ignoreCase = true)
val buildToolsVersion = android.buildToolsVersion

val fetchEchoStreamTV = tasks.register<FetchCompanionApkTask>("fetchEchoStreamTV") {
    group = "companion"
    description = "Downloads the latest EchoStreamTV Android release APK into companion/."
    repo.set(providers.gradleProperty("echostream.repo").orElse("joe2w1/EchoStreamTV"))
    tag.set(providers.gradleProperty("echostream.tag").orElse(""))
    assetPattern.set("*-android.apk")
    expectedPackage.set("com.echostream.tv")
    outputDir.set(companionDir)
    aapt2.set(
        androidComponents.sdkComponents.sdkDirectory.map {
            it.dir("build-tools/$buildToolsVersion").file(if (isWindows) "aapt2.exe" else "aapt2")
        }
    )
}

val installEchoStreamTV = tasks.register<InstallCompanionApkTask>("installEchoStreamTV") {
    group = "companion"
    description = "Installs the EchoStreamTV APK from companion/ on the connected device."
    apkDir.set(companionDir)
    adb.set(androidComponents.sdkComponents.adb)
    mustRunAfter(fetchEchoStreamTV)
}

if (releaseSigning == null) {
    val unsignedWarning = "Release signing isn't configured (no keystore.properties or ONN_KEYSTORE_* variables); " +
        "the release APK will be unsigned and can't be installed. See README, \"Release signing\"."
    tasks.matching { it.name == "assembleRelease" }.configureEach {
        doFirst { logger.warn(unsignedWarning) }
    }
}

tasks.register("installAllDebug") {
    group = "companion"
    description = "Fetches and installs EchoStreamTV, then installs the debug launcher."
    dependsOn(fetchEchoStreamTV, installEchoStreamTV, "installDebug")
}

tasks.register("installAllRelease") {
    group = "companion"
    description = "Fetches and installs EchoStreamTV, then installs the signed release launcher."
    dependsOn(fetchEchoStreamTV, installEchoStreamTV, "installRelease")
}
