plugins {
    alias(androidx.plugins.library.multi.platform)
    kotlin("multiplatform")
    kotlin("plugin.serialization")
    id("tz.co.asoft.library")
}

description = "A kotlin multiplatform implementation of files on diffrent file systems"

kotlin {
    if (Targeting.ANDROID) android {
        namespace = "tz.co.asoft.kiota.file.system"
        minSdk = 8
        compileSdk { version = release(androidx.versions.compile.sdk.get().toInt()) }
    }
    if (Targeting.JVM) jvm { library() }
    if (Targeting.JS) js(IR) { library() } //
    if (Targeting.WASM) wasmJs { library() }
    val osxTargets = if (Targeting.OSX) (iosTargets() + macOsTargets()) else listOf()
    val linuxTargets = if (Targeting.LINUX) linuxTargets() else listOf()

    applyDefaultHierarchyTemplate()

    sourceSets {
        val commonMain by getting {
            dependencies {
                api(projects.kiotaFileCore)
                api(kotlinx.coroutines.core)
            }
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

        val darwinMain by creating {
            dependsOn(commonMain)
        }

        val linuxMain by getting {
            dependsOn(commonMain)
        }

        webMain.dependencies {
            api(kotlinx.browser)
        }

        osxTargets.forEach {
            val main by it.compilations.getting {}
            main.defaultSourceSet {
                dependsOn(darwinMain)
            }
        }

        linuxTargets.forEach {
            val main by it.compilations.getting {}
            main.defaultSourceSet {
                dependsOn(linuxMain)
            }
        }
    }
}
