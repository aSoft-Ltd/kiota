plugins {
    alias(androidx.plugins.library.multi.platform)
    kotlin("multiplatform")
    kotlin("plugin.serialization")
    id("tz.co.asoft.library")
}

description = "A kotlin multiplatform abstraction for managing files provided by systems on different platforms"

kotlin {
    if (Targeting.ANDROID) android {
        namespace = "tz.co.asoft.kiota.file.manager.system"
        minSdk = 8
        compileSdk { version = release(androidx.versions.compile.sdk.get().toInt()) }
    }
    if (Targeting.JVM) jvm { library() }
    if (Targeting.JS) js(IR) { library() } //
    if (Targeting.WASM) wasmJs { library() }
    val iosTargets = if (Targeting.OSX) iosTargets() else listOf()

    applyDefaultHierarchyTemplate()

    sourceSets {
        val commonMain by getting {
            dependencies {
                api(projects.kiotaFileManagerCore)
                api(projects.kiotaFilePickerSystem)
            }
        }

        webMain.dependencies {
            api(kotlinx.browser)
        }

        val wasmMain by creating {
            dependsOn(commonMain)
            dependencies {
                api(kotlinx.browser)
            }
        }

        if (Targeting.WASM) {
            val wasmJsMain by getting {
                dependsOn(wasmMain)
            }
        }

        val iosMain by getting {
            dependsOn(commonMain)
        }

        val linuxMain by creating {
            dependsOn(commonMain)
        }

        iosTargets.forEach {
            val main by it.compilations.getting {}
            main.defaultSourceSet {
                dependsOn(iosMain)
            }
        }
    }
}
