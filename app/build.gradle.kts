// Постійний ключ підпису релізу (TASK-01.05, Q-05) береться лише з оточення CI:
// MAILMANAGER_KEYSTORE_FILE (PKCS12), MAILMANAGER_KEYSTORE_PASSWORD, MAILMANAGER_KEY_ALIAS.
// Без них release збирається непідписаним; ключ і паролі в репозиторій не потрапляють.
val releaseKeystore: File? = System.getenv("MAILMANAGER_KEYSTORE_FILE")?.let(::File)?.takeIf { it.isFile }

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "io.github.winneryuriy.mailmanager"
    // Compose BOM вимагає компіляції з API 37.1+; targetSdk лишається 36 (DEC-009).
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "io.github.winneryuriy.mailmanager"
        minSdk = 29
        targetSdk = 36
        versionCode = (System.getenv("BUILD_NUMBER") ?: "1").toInt()
        versionName = "0.1.${System.getenv("BUILD_NUMBER") ?: "0"}-alpha"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = releaseKeystore
                storePassword = System.getenv("MAILMANAGER_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("MAILMANAGER_KEY_ALIAS")
                keyPassword = System.getenv("MAILMANAGER_KEY_PASSWORD") ?: System.getenv("MAILMANAGER_KEYSTORE_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            // Тестові збірки ставляться поруч із майбутнім релізом, а не замість нього.
            applicationIdSuffix = ".debug"
            resValue("string", "app_name", "Mail Manager debug")
        }
        release {
            resValue("string", "app_name", "Mail Manager")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (releaseKeystore != null) {
                signingConfig = signingConfigs.getByName("release")
            }
            // DEC-018 (2026-12-20): один APK для телефонів arm64-v8a і armeabi-v7a.
            // Debug-збірки лишають усі ABI, щоб працював емулятор x86_64.
            ndk {
                abiFilters += setOf("arm64-v8a", "armeabi-v7a")
            }
        }
    }

    androidResources {
        // Лише мови застосунку (DEC-025): переклади бібліотек на інші мови не потрапляють в APK.
        localeFilters += setOf("en", "uk")
    }

    buildFeatures {
        compose = true
        resValues = true
    }

    lint {
        lintConfig = file("lint.xml")
        abortOnError = true
        checkDependencies = false
        textReport = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":platform"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)

    testImplementation(libs.junit4)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
}
