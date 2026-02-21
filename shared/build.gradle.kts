import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.NativeBuildType

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room)
    alias(libs.plugins.kotlin.serialization)
    kotlin("native.cocoapods")
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

//    iosArm64()
    iosSimulatorArm64()

    cocoapods {
        summary = "Shared module for OnDot"
        homepage = "https://github.com/jie/ondot"
        version = "1.0"
        ios.deploymentTarget = "16.0"  // Podfile이랑 통일

        framework {
            baseName = "shared"
            isStatic = true
        }

        xcodeConfigurationToNativeBuildType["Debug"] = NativeBuildType.DEBUG
        xcodeConfigurationToNativeBuildType["Release"] = NativeBuildType.RELEASE

//        pod("FirebaseCore") { version = "~> 12.9.0" }
        pod("FirebaseAuth") { version = "~> 12.9.0" }
        pod("FirebaseFirestore") { version = "~> 12.9.0" }
        pod("FirebaseMessaging") { version = "~> 12.9.0" }
        pod("FirebaseFunctions") { version = "~> 12.9.0" }
        pod("FirebaseFirestoreInternal") { version = "~> 12.9.0" }
    }

//    jvm()

    sourceSets {
        androidMain.dependencies {
            implementation(libs.ktor.client.android)
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.bundles.firebase.android)
            implementation(libs.koin.android)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        commonMain.dependencies {
            implementation(libs.room.runtime)
            implementation(libs.bundles.koin.common)
            implementation(libs.bundles.ktor.common)
            implementation(libs.lifecycle.viewmodel.savedstate)
            implementation(libs.napier)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

android {
    namespace = "com.jie.ondot.shared"
    compileSdk = libs.versions.android.compileSdk.get().toInt()
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    add("androidMainImplementation", platform(libs.firebase.bom))
    add("kspAndroid", libs.room.compiler)
//    add("kspIosArm64", libs.room.compiler)
    add("kspIosSimulatorArm64", libs.room.compiler)
}
