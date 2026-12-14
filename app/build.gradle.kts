import org.gradle.testing.jacoco.tasks.JacocoReport
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("jacoco")
    id("org.jlleitschuh.gradle.ktlint")
}

android {
    namespace = "com.sayan.learnjapanese"
    compileSdk = 35

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    defaultConfig {
        applicationId = "com.sayan.learnjapanese"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures { compose = true }

    lint {
        abortOnError = true
        // Existing dependency freshness/custom-check diagnostics are not actionable
        // in this pinned AGP/SDK toolchain; source errors remain fatal.
        disable +=
            setOf(
                "AndroidGradlePluginVersion",
                "DiscouragedApi",
                "GradleDependency",
                "IconLocation",
                "LockedOrientationActivity",
                "MutableCollectionMutableState",
                "NewerVersionAvailable",
                "ObsoleteLintCustomCheck",
                "ObsoleteSdkInt",
                "OldTargetApi",
                "Typos",
                "UnusedResources",
                "UseKtx",
            )
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    val signingProperties =
        Properties().apply {
            val propertiesFile = rootProject.file("local.properties")
            if (propertiesFile.exists()) propertiesFile.inputStream().use(::load)
        }
    val releaseStore = System.getenv("ANDROID_KEYSTORE_FILE") ?: signingProperties.getProperty("RELEASE_STORE_FILE")
    val releaseStorePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD") ?: signingProperties.getProperty("RELEASE_STORE_PASSWORD")
    val releaseKeyAlias = System.getenv("ANDROID_KEY_ALIAS") ?: signingProperties.getProperty("RELEASE_KEY_ALIAS")
    val releaseKeyPassword = System.getenv("ANDROID_KEY_PASSWORD") ?: signingProperties.getProperty("RELEASE_KEY_PASSWORD")
    if (!releaseStore.isNullOrBlank() && !releaseStorePassword.isNullOrBlank() && !releaseKeyAlias.isNullOrBlank() &&
        !releaseKeyPassword.isNullOrBlank()
    ) {
        signingConfigs {
            create("release") {
                storeFile = rootProject.file(releaseStore)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
        buildTypes.getByName("release").signingConfig = signingConfigs.getByName("release")
    }
}

ktlint {
    version.set("1.7.1")
    android.set(true)
    outputToConsole.set(true)
}

dependencies {
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation.compose)
    implementation(libs.serialization.json)
    implementation(libs.glance.appwidget)
    implementation(libs.glance.material3)
    implementation(libs.work.runtime.ktx)
    implementation(libs.hilt.work)
    ksp(libs.room.compiler)
    ksp(libs.hilt.compiler)
    ksp(libs.hilt.work.compiler)
    implementation(platform("androidx.compose:compose-bom:2025.10.01"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui-text-google-fonts")
    implementation("androidx.navigation:navigation-compose:2.9.0")
    implementation("androidx.datastore:datastore-preferences:1.1.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("androidx.test.ext:junit:1.2.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    testImplementation(libs.room.testing)
    testImplementation(libs.hilt.android.testing)
    testImplementation(libs.work.testing)
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

jacoco {
    toolVersion = "0.8.13"
}

tasks.withType<Test>().configureEach {
    extensions.configure<org.gradle.testing.jacoco.plugins.JacocoTaskExtension> {
        isIncludeNoLocationClasses = true
        excludes = listOf("jdk.internal.*")
    }
}

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")
    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(false)
    }
    val kotlinClasses =
        fileTree(layout.buildDirectory) {
            include("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes/**/*.class")
            exclude("**/R.class", "**/R$*.class", "**/BuildConfig.class", "**/Manifest*.*", "**/*ComposableSingletons*.*")
        }
    classDirectories.setFrom(kotlinClasses)
    sourceDirectories.setFrom(files("src/main/kotlin"))
    executionData.setFrom(
        fileTree(layout.buildDirectory) {
            include("jacoco/testDebugUnitTest.exec", "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec")
        },
    )
}

tasks.register<Exec>("runDebug") {
    dependsOn("installDebug")
    commandLine("adb", "shell", "am", "start", "-n", "com.sayan.learnjapanese/com.sayan.learnjapanese.MainActivity")
}
