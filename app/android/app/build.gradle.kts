plugins {
    id("com.android.application")
    // The Flutter Gradle Plugin must be applied after the Android and Kotlin Gradle plugins.
    id("dev.flutter.flutter-gradle-plugin")
}

android {
    namespace = "com.visionengine"
    // Pinned 37 (not flutter.compileSdkVersion=36): permission_handler_android
    // requires SDK 37+. Proven device build: AGP 9.1.0 + Gradle 9.3.1 + Moto G
    // debug APK, 2026-09-15 (D2 run). Revisit only in a dedicated toolchain
    // session per ADR-002.
    compileSdk = 37
    ndkVersion = flutter.ndkVersion

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    defaultConfig {
        applicationId = "com.visionengine"
        // You can update the following values to match your application needs.
        // For more information, see: https://flutter.dev/to/review-gradle-config.
        // Vision Engine floor: minSdk 26 (scoped-storage + SAF rename path, BP-05).
        minSdk = 26
        targetSdk = flutter.targetSdkVersion
        // Uses the version code from pubspec.yaml. When using split APKs, 1000 * ABI_VERSION
        // is added automatically by Flutter. (https://developer.android.com/studio/build/configure-apk-splits#configure-APK-versions)
        // You can force using the value of versionCode by specifying the `-P force-version-code-ignoring-abi=true`
        // flag during build.
        versionCode = flutter.versionCode
        versionName = flutter.versionName

        ndk {
            // 64-bit only: drops ~30% APK bloat (tagger pattern, BP-05).
            abiFilters += listOf("arm64-v8a", "x86_64")
        }
    }

    buildTypes {
        release {
            // Signing route is still OPEN (Glenn): debug keys until decided.
            signingConfig = signingConfigs.getByName("debug")
            // Release gate (2026-12-10): R8 + resource shrinking ON.
            // The mapping file is the upload symbol artifact:
            // build/app/outputs/mapping/release/mapping.txt - archive it with
            // every release build (Play Console upload once a signing route
            // exists).
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

flutter {
    source = "../.."
}

dependencies {
    // 2B extraction path (ADR-003): platform-canonical EXIF reader —
    // JPEG/PNG/WebP/HEIC/DNG reads. Pinned 1.4.1 (verified Jetpack release
    // 2025-04-23; needs compileSdk 34+, we pin 37; minSdk floor satisfied
    // by our minSdk 26). No Dart EXIF package by design (single path).
    implementation("androidx.exifinterface:exifinterface:1.4.1")
}

// 16 KB page-size gate (2026-12-10): Play requires 16 KB-aligned native
// libraries. zipalign -c -P 16 4 verifies the packaged APK; run this task
// as part of the release gate (needs ANDROID_HOME/ANDROID_SDK_ROOT).
tasks.register("check16kb") {
    dependsOn("assembleDebug")
    doLast {
        val apk = layout.buildDirectory
            .file("outputs/apk/debug/app-debug.apk")
            .get().asFile
        if (!apk.isFile) {
            throw GradleException("APK not found: $apk")
        }
        val sdk = System.getenv("ANDROID_HOME")
            ?: System.getenv("ANDROID_SDK_ROOT")
            ?: throw GradleException("ANDROID_HOME is not set")
        val buildTools = File(sdk, "build-tools")
            .listFiles { f -> f.isDirectory }
            ?.maxByOrNull { it.name }
            ?: throw GradleException("no build-tools under $sdk")
        val exe = listOf("zipalign.exe", "zipalign")
            .map { File(buildTools, it) }
            .firstOrNull { it.isFile }
            ?: throw GradleException("zipalign not found in $buildTools")
        val process = ProcessBuilder(
            exe.absolutePath, "-c", "-P", "16", "4", apk.absolutePath,
        ).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().readText()
        if (process.waitFor() != 0) {
            throw GradleException("16 KB alignment check failed: $output")
        }
        logger.lifecycle("16 KB alignment: OK (${apk.name})")
    }
}
