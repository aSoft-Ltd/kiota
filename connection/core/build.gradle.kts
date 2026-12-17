plugins {
    alias(androidx.plugins.library.multi.platform)
    kotlin("multiplatform")
    kotlin("plugin.serialization")
    id("tz.co.asoft.library")
}

description = "A kotlin multiplatform abstraction for observing internet connection"

kotlin {
    if (Targeting.ANDROID)  android {
        namespace = "tz.co.asoft.kiota.file.connection"
        minSdk = 21
        compileSdk { version = release(androidx.versions.compile.sdk.get().toInt()) }
    }
    if (Targeting.JVM) jvm { library() }
    if (Targeting.JS) js(IR) { library() } //
    if (Targeting.WASM) wasmJs { library() }
    if (Targeting.WASM) wasmWasi { library() }
    if (Targeting.OSX) osxTargets() else listOf()
    if (Targeting.LINUX) linuxTargets() else listOf()
    if (Targeting.MINGW) mingwTargets() else listOf()

    applyDefaultHierarchyTemplate()

    sourceSets {
        val commonMain by getting {
            dependencies {
                api(libs.cinematic.live.core)
                api(kotlinx.coroutines.core)
            }
        }

        webMain.dependencies {
            implementation(kotlinx.browser)
        }
    }
}
