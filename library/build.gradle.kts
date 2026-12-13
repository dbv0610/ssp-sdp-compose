plugins {
    alias(libs.plugins.multiplatform)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.android.kmp.library)
    id("maven-publish")
}

group = "com.sdp.ssp"
version = System.getenv("VERSION") ?: "2.0.0"

kotlin {
    // AGP 9: Android target of a KMP library is configured by the
    // com.android.kotlin.multiplatform.library plugin (androidTarget {} is gone).
    android {
        namespace = "com.ssp.kmp"
        compileSdk {
            version = release(37) { minorApiLevel = 1 }
        }
        minSdk = 24
        // Do not force consumers onto our compileSdk (AGP defaults this to it).
        aarMetadata {
            minCompileSdk = 34
        }
    }

    listOf(iosArm64(), iosSimulatorArm64()).forEach {
        it.binaries.framework {
            baseName = "SdpSsp"
            isStatic = true
        }
    }

    jvm()

    wasmJs {
        browser()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.compose.foundation)
            api(libs.compose.material3)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }

        androidMain.dependencies {
            implementation(libs.androidx.window)
            implementation(libs.androidx.core)
        }
    }
}

publishing {
    publications.withType<MavenPublication> {
        artifactId = artifactId.replace("library", "kmp")
        pom {
            name.set("SDP SSP Compose Multiplatform")
            description.set("Material 3 scalable DP and SP size units for Compose Multiplatform (Android, iOS, Desktop, Wasm)")
            url.set("https://github.com/dbv0610/sdp-ssp-compose")
        }
    }
}

// The library has no Compose UI tests (only plain kotlin.test), so the Compose 1.13+
// check that wasmJs UI tests can load Skiko (CMP-4906) does not apply. Declaring
// `binaries.executable()` instead breaks the library's webpack bundle (no skiko.mjs).
tasks.matching { it.name == "checkComposeUiTestConfigurationForWasmJs" }.configureEach {
    enabled = false
}
