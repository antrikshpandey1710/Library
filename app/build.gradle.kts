import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Automatically increment versionCode on every GitHub Actions build so new APKs
// update cleanly over already-installed versions without requiring an uninstall.
val ciRunNumber = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull()
val appVersionCode = if (ciRunNumber != null) 100 + ciRunNumber else 100
val appVersionName = if (ciRunNumber != null) "1.0.$ciRunNumber" else "1.0.0"

// Ensure every local and CI build signs with the exact same persistent certificate
// so Android allows seamless in-place APK upgrades without signature conflicts.
val customKeystorePath = System.getenv("KEYSTORE_PATH")
val customKeystorePassword = System.getenv("KEYSTORE_PASSWORD")
val customKeyAlias = System.getenv("KEY_ALIAS")
val customKeyPassword = System.getenv("KEY_PASSWORD")

val stableKeystoreFile = layout.buildDirectory.file("signing/stable.keystore").get().asFile
val bundledKeystoreBase64 = rootProject.file("debug.keystore.base64")

val resolvedKeystoreFile: java.io.File? = when {
    !customKeystorePath.isNullOrBlank() && file(customKeystorePath).exists() -> file(customKeystorePath)
    bundledKeystoreBase64.exists() -> {
        stableKeystoreFile.parentFile.mkdirs()
        val decoded = Base64.getMimeDecoder().decode(bundledKeystoreBase64.readText().trim())
        if (!stableKeystoreFile.exists() || !stableKeystoreFile.readBytes().contentEquals(decoded)) {
            stableKeystoreFile.writeBytes(decoded)
        }
        stableKeystoreFile
    }
    else -> null
}

val hasCustomSigning = !customKeystorePath.isNullOrBlank() &&
    !customKeystorePassword.isNullOrBlank() &&
    !customKeyAlias.isNullOrBlank() &&
    !customKeyPassword.isNullOrBlank() &&
    file(customKeystorePath).exists()

android {
    namespace = "com.vaibhavpandey.divyabuzzlibrary"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.vaibhavpandey.divyabuzzlibrary"
        minSdk = 23
        targetSdk = 35
        versionCode = appVersionCode
        versionName = appVersionName
    }

    signingConfigs {
        create("stable") {
            if (hasCustomSigning) {
                storeFile = file(customKeystorePath!!)
                storePassword = customKeystorePassword
                keyAlias = customKeyAlias
                keyPassword = customKeyPassword
            } else if (resolvedKeystoreFile != null) {
                storeFile = resolvedKeystoreFile
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = if (resolvedKeystoreFile != null) {
                signingConfigs.getByName("stable")
            } else {
                signingConfigs.getByName("debug")
            }
        }
        debug {
            isMinifyEnabled = false
            if (resolvedKeystoreFile != null) {
                signingConfig = signingConfigs.getByName("stable")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
}
