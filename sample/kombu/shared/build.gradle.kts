import com.codingfeline.buildkonfig.compiler.FieldSpec
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.allopen)
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.buildKonfig)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.serialization)
    alias(libs.plugins.koin.compiler)
    alias(libs.plugins.mokkery)
    alias(libs.plugins.detekt)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    jvm()

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser {
            testTask {
                useKarma {
                    useChromeHeadlessNoSandbox()
                }
            }
        }
        binaries.executable()
    }

    android {
       namespace = "dev.appoutlet.kombu.shared"
       compileSdk {
           version = release(libs.versions.android.compileSdk.get().toInt()) {
               minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
           }
       }
       minSdk = libs.versions.android.minSdk.get().toInt()

       compilerOptions { jvmTarget = JvmTarget.JVM_11 }
       androidResources { enable = true }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.ui.tooling.preview)
        }

        commonMain.dependencies {
            implementation(projects.umamiApi)
            implementation(libs.ktor.client.core)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.material3.adaptive)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.ui.tooling.preview)
            implementation(libs.lifecycle.viewmodelCompose)
            implementation(libs.lifecycle.runtimeCompose)
            implementation(libs.lifecycle.viewmodelNavigation3)
            implementation(libs.navigation3.ui)
            implementation(libs.window.core)
            implementation(libs.lucide)
            implementation(libs.ksafe)
            implementation(libs.kermit)
            implementation(libs.kermit.koin)
            implementation(libs.koin.annotations)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.orbit.compose)
            implementation(libs.orbit.core)
            implementation(libs.orbit.viewmodel)
        }

        commonTest.dependencies {
            implementation(libs.compose.ui.test)
            implementation(libs.coroutines.test)
            implementation(libs.kotest.assertions)
            implementation(libs.kotlin.test)
            implementation(libs.ktor.client.mock)
            implementation(libs.ktor.serialization.json)
            implementation(libs.orbit.test)
        }

        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.coroutines.swing)
        }

        webMain.dependencies {
            implementation(libs.kotlin.wrappers.browser)
            implementation(libs.navigation3.browser)
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.ui.tooling)
    detektPlugins(libs.detekt.formatting)
}

detekt {
    autoCorrect = true
    config.setFrom(file("$rootDir/detekt.yml"))
    buildUponDefaultConfig = true
    source.setFrom(
        "src/commonMain/kotlin",
        "src/commonTest/kotlin",
        "src/androidMain/kotlin",
        "src/iosMain/kotlin",
        "src/iosTest/kotlin",
        "src/jvmMain/kotlin",
        "src/webMain/kotlin",
    )
}

buildkonfig {
    packageName = "dev.appoutlet.kombu"
    exposeObjectWithName.set("BuildKonfig")

    defaultConfigs {
        buildConfigField(FieldSpec.Type.INT, "versionCode", libs.versions.kombu.versionCode.get())
        buildConfigField(FieldSpec.Type.STRING, "versionName", libs.versions.kombu.versionName.get())
        buildConfigField(FieldSpec.Type.STRING, "versionUuid", libs.versions.kombu.versionUuid.get())
        buildConfigField(FieldSpec.Type.BOOLEAN, "isDebug", "true")
    }

    defaultConfigs("release") {
        buildConfigField(FieldSpec.Type.BOOLEAN, "isDebug", "false")
    }
}

allOpen {
    annotations("dev.appoutlet.kombu.core.allopen.Open")
}

mokkery {
    stubs.allowConcreteClassInstantiation.set(true)
}
