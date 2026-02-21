import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    listOf(
//        iosArm64()
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = false
        }

        iosTarget.binaries.all {
            freeCompilerArgs += listOf(
                "-Xoverride-konan-properties=osVersionMin.ios_simulator_arm64=16.0"
            )

            val derivedData = System.getenv("CONFIGURATION_BUILD_DIR")
                ?: "${System.getProperty("user.home")}/Library/Developer/Xcode/DerivedData/iosApp-efxwbkvexqvoqucgsvfafwfyrufo/Build/Products/Debug-iphonesimulator"

            linkerOpts(
                "-F$derivedData/FirebaseAuth",
                "-F$derivedData/FirebaseFirestore",
                "-F$derivedData/FirebaseFunctions",
                "-F$derivedData/FirebaseMessaging",
                "-F$derivedData/FirebaseFirestoreInternal",
                "-F$derivedData/FirebaseCore",
                "-F$derivedData/FirebaseCoreInternal",
                "-F$derivedData/FirebaseCoreExtension",
                "-F$derivedData/FirebaseAppCheckInterop",
                "-F$derivedData/FirebaseAuthInterop",
                "-F$derivedData/GoogleUtilities",
                "-F$derivedData/GTMSessionFetcher",
                "-F$derivedData/RecaptchaInterop",
            )
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.koin.android)
            implementation(libs.firebase.messaging)
            implementation(libs.firebase.crashlytics)
            implementation(libs.firebase.analytics)
        }

        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.androidx.navigation.compose)
            implementation(libs.bundles.koin.common)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.atomicfu)
            implementation(libs.napier)
            implementation(libs.compottie)
            implementation(libs.compottie.dot)
            implementation(projects.shared)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

android {
    namespace = "com.jie.ondot"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.jie.ondot"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    add("androidMainImplementation", platform(libs.firebase.bom))
    implementation(libs.play.services.base)
    debugImplementation(libs.compose.uiTooling)
}
