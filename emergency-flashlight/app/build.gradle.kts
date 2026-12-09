import java.util.Properties
plugins {
    id("jacoco")
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// Room exports the schema JSON on every build; it is the source for the ER diagram in the report.
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

val firebaseApiKey = providers.gradleProperty("pmssFirebaseApiKey")
    .orElse(providers.environmentVariable("PMSS_FIREBASE_API_KEY"))
    .orElse(providers.fileContents(rootProject.layout.projectDirectory.file("local.properties")).asText.map { contents ->
        Properties().apply { load(contents.reader()) }.getProperty("pmss.firebaseApiKey").orEmpty()
    })
    .getOrElse("")
    .trim()
require(firebaseApiKey.matches(Regex("[A-Za-z0-9_-]*"))) { "Invalid Firebase API key configuration." }

android {
    namespace = "com.example.lab1"
    compileSdk { version = release(37) }

    defaultConfig {
        applicationId = "com.example.lab1"
        minSdk = 31
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "FIREBASE_API_KEY", "\"$firebaseApiKey\"")
    }

    signingConfigs {
        create("release") {
            val signingFile = rootProject.file(".signing/release.properties")
            check(signingFile.exists()) { "Missing local signing configuration: " + signingFile.absolutePath }
            run {
                val signingValues = Properties().apply { signingFile.inputStream().use { load(it) } }
                storeFile = rootProject.file(".signing/" + signingValues.getProperty("storeFile"))
                storePassword = signingValues.getProperty("storePassword")
                keyAlias = signingValues.getProperty("keyAlias")
                keyPassword = signingValues.getProperty("keyPassword")
            }
        }
    }
    testCoverage { jacocoVersion = "0.8.14" }
    buildTypes {
        debug { enableUnitTestCoverage = true; enableAndroidTestCoverage = true }
        release {
            isDebuggable = false
            signingConfig = signingConfigs.getByName("release")
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures { compose = true; buildConfig = true }
}

dependencies {
    implementation("io.insert-koin:koin-android:4.1.1")
    implementation("io.insert-koin:koin-androidx-compose:4.1.1")
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.vico.compose.m3)
    implementation(libs.tflite)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}





jacoco { toolVersion = "0.8.14" }
val authoredClasses = fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) {
    exclude("**/R.class", "**/R$*.class", "**/BuildConfig.class", "**/*_Impl*.class", "**/ComposableSingletons*.class")
}
tasks.register<JacocoReport>("unitCoverage") {
    dependsOn("testDebugUnitTest")
    executionData.from(fileTree(layout.buildDirectory.dir("outputs/unit_test_code_coverage/debugUnitTest")) { include("**/*.exec") })
    classDirectories.from(authoredClasses)
    sourceDirectories.from(files("src/main/java"))
    reports { xml.required.set(true); html.required.set(true) }
}
tasks.register<JacocoReport>("logicCoverage") {
    dependsOn("testDebugUnitTest")
    executionData.from(fileTree(layout.buildDirectory.dir("outputs/unit_test_code_coverage/debugUnitTest")) { include("**/*.exec") })
    classDirectories.from(authoredClasses.matching {
        include("**/domain/**", "**/data/repository/**", "**/data/remote/SensorPayload*", "**/data/local/SensorRecordKt*", "**/presentation/analytics/AnalyticsContractKt*")
    })
    sourceDirectories.from(files("src/main/java"))
    reports { xml.required.set(true); html.required.set(true) }
}
