plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "io.github.winneryuriy.mailmanager.platform"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        minSdk = 29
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
    api(project(":core"))

    testImplementation(libs.junit4)
}
