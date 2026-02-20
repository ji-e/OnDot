import org.jetbrains.kotlin.gradle.dsl.JvmTarget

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

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "shared"
        }
    }

    jvm()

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
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }

    cocoapods {
        summary = "OnDot Shared Module"
        homepage = "https://ondot.app"
        version = "1.0"
        ios.deploymentTarget = "16.0"
        podfile = project.file("../iosApp/Podfile")

        val firebaseVersion = "~> 11.0"
        pod("FirebaseCore") { version = firebaseVersion }
        pod("FirebaseAuth") { version = firebaseVersion }
        pod("FirebaseFirestore") { version = firebaseVersion }
        pod("FirebaseMessaging") { version = firebaseVersion }
        pod("FirebaseFunctions") { version = firebaseVersion }
        pod("FirebaseFirestoreInternal") { version = firebaseVersion }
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
    // Kotlin Multiplatform에서 Firebase BoM을 가장 안정적으로 적용하는 방식입니다.
    add("androidMainImplementation", platform(libs.firebase.bom))

    add("kspAndroid", libs.room.compiler)
    add("kspIosX64", libs.room.compiler)
    add("kspIosArm64", libs.room.compiler)
    add("kspIosSimulatorArm64", libs.room.compiler)
}
