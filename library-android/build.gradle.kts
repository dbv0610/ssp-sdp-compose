import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.compiler)
    id("maven-publish")
}

group = "com.sdp.ssp"
version = System.getenv("VERSION") ?: "2.0.1"

kotlin {
    coreLibrariesVersion = "2.2.21" // stdlib version published in the POM
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        // Latest compiler; 2.2 metadata is readable by Kotlin 2.1+ consumers
        // (a compiler reads metadata up to one version ahead). 2.1 is deprecated.
        languageVersion.set(KotlinVersion.KOTLIN_2_2)
        apiVersion.set(KotlinVersion.KOTLIN_2_2)
    }
}

android {
    namespace = "com.sdp.ssp.android"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }
    defaultConfig {
        minSdk = 24
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Do not force consumers onto our compileSdk (AGP defaults this to it).
        aarMetadata {
            minCompileSdk = 34
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

dependencies {
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.window)
    implementation(libs.androidx.core)

    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:2.2.21")
    testImplementation("junit:junit:4.13.2")

    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("org.jetbrains.kotlin:kotlin-test-junit:2.2.21")
}

afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                groupId = "com.sdp.ssp"
                artifactId = "android"
                pom {
                    name.set("SDP SSP Android")
                    description.set("Scalable DP and SP size units for Android Compose")
                    url.set("https://github.com/dbv0610/sdp-ssp-compose")
                }
            }
        }
    }
}

// XmlComposeSyncTest reads the XML dimens from disk: re-run it whenever they change.
tasks.withType<Test>().configureEach {
    inputs.dir("src/main/res").withPropertyName("dimenResources")
}
