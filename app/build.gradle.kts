@file:OptIn(ExperimentalKotlinGradlePluginApi::class)

import com.android.build.api.variant.BuildConfigField
import com.google.gms.googleservices.GoogleServicesPlugin
import org.gradle.kotlin.dsl.kotlin
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    id("com.google.devtools.ksp")
    alias(libs.plugins.dagger.hilt.android)
    alias(libs.plugins.gms.google.services)
}

val localProperties = Properties().apply {
    load(FileInputStream(rootProject.file("local.properties")))
}

android {
    namespace = "com.example.memories"
    compileSdk = 36

    flavorDimensions += "backend"

    defaultConfig {
        applicationId = "com.example.memories"
        minSdk = 31
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String","apiKey",localProperties.getProperty("API_KEY"))

    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    productFlavors {
        create("base"){
            dimension = "backend"
            applicationIdSuffix = ".base"
            versionNameSuffix = "-base"
        }
        create("firebase"){
            dimension = "backend"
            applicationIdSuffix = ".firebase"
            versionNameSuffix = "-firebase"
        }
        create("springboot"){
            dimension = "backend"
            applicationIdSuffix = ".springboot"
            versionNameSuffix = "-springboot"
        }
    }

    // Code shared by the flavors that have a remote backend; base doesn't compile it.
    sourceSets {
        listOf("firebase", "springboot").forEach { flavor ->
            getByName(flavor).kotlin.directories.add("src/remote/java")
            getByName("test${flavor.replaceFirstChar(Char::uppercase)}").kotlin.directories.add("src/testRemote/java")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions{
        unitTests{
            isIncludeAndroidResources = true
            isReturnDefaultValues = true
        }
    }

    packaging {
        resources {
            // Exclude duplicate license files from the final build packaging
            excludes += "/META-INF/LICENSE.md"
            excludes += "/META-INF/LICENSE-notice.md"

            // Alternatively, if you hit more JUnit metadata conflicts:
            // pickFirst 'META-INF/LICENSE.md'
        }
    }

}

googleServices{
    missingGoogleServicesStrategy = GoogleServicesPlugin.MissingGoogleServicesStrategy.IGNORE
}


androidComponents{
    onVariants(selector().withFlavor("backend" to "springboot")) { variant ->
        val backendUrl = if (variant.buildType == "debug") {
            // The default is this computer as seen from the emulator. For a phone, set BACKEND_URL to
            // http://localhost:8080/ in local.properties and run `adb reverse tcp:8080 tcp:8080`.
            localProperties.getProperty("BACKEND_URL", "http://10.0.2.2:8080/")
        } else {
            // TODO: the production URL. Until there is one, release builds can't reach any server.
            "https://backend.invalid/"
        }
        variant.buildConfigFields?.put(
            "backendUrl",
            BuildConfigField("String", "\"$backendUrl\"", null)
        )
    }
    ksp{
        arg("room.schemaLocation", "$projectDir/schemas")
    }
    kotlin {
        target {
            compilerOptions {
                jvmTarget.set(JvmTarget.JVM_17)
            }
        }
        compilerOptions {
            freeCompilerArgs.add("-Xexplicit-backing-fields")
            freeCompilerArgs.add("-XXLanguage:+ExplicitBackingFields")
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.expressvie)
    implementation(libs.androidx.material3.icons)
    implementation(libs.core.ktx)

    testImplementation(libs.junit)
//    testImplementation(libs.junit.jupiter)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    // Serialization
    implementation(libs.kotlinx.serialization.json)
    // Compose navigation
    implementation(libs.androidx.navigation)

    // camerax
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.compose)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.extensions)
    implementation(libs.androidx.camera.video)

    // coil
    implementation(libs.coil.compose)
    implementation(libs.coil.network)
    implementation(libs.coil.video)

    // hilt
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.android)
    // hilt-navigation compose
    implementation(libs.hilt.navigation.compose)

    // exoplayer
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.dash)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.compose)

    // paging 3
    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.paging.compose)

    // datastore
    implementation(libs.androidx.datastore.preferences)

    // room
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.paging)

    implementation(libs.dotlottie.android)


    // work manager

    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.hilt.work)

    ksp(libs.androidx.hilt.work.compiler)


    // retrofit
    implementation(libs.squareup.retrofit)
    implementation(libs.retrofit.gson.convertor)

    // biometric
    implementation(libs.androidx.biometric)

    // adaptive
    implementation(libs.androidx.material3.adaptive)
    implementation(libs.androidx.material3.adaptive.layout)
    implementation(libs.androidx.material3.adaptive.navigation)
    implementation(libs.androidx.window)


    // color picker
    implementation(libs.skydoves.colorpicker)

    // mlkit
    implementation(libs.mlkit.image.labeling)


    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.io.mockk)
    testImplementation(libs.androidx.paging.testing)
    testImplementation(libs.squareup.mockwebserver)


    testImplementation("org.robolectric:robolectric:4.12")

//    testImplementation(platform(libs.junit.bom))
//    testRuntimeOnly(libs.junit.platform.launcher)

    androidTestImplementation("io.mockk:mockk-android:1.14.11")


    "firebaseImplementation"(platform(libs.google.firebase.bom))
    "firebaseImplementation"(libs.firebase.auth)
    "firebaseImplementation"(libs.firebase.firestore)

}
