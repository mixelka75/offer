import java.io.File
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val signingPropsFile =
    providers
        .gradleProperty("offerSigningProperties")
        .map { File(it) }
        .orElse(File(System.getProperty("user.home"), ".config/offer-android/keystore.properties"))
        .get()
val signingProps =
    Properties().apply { if (signingPropsFile.exists()) signingPropsFile.inputStream().use(::load) }
val hasReleaseSigning =
    signingPropsFile.exists() &&
        listOf("storeFile", "storePassword", "keyAlias", "keyPassword").all {
            !signingProps.getProperty(it).isNullOrBlank()
        }

android {
    namespace = "ru.offer.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "ru.offer.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "0.2.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    androidResources { localeFilters += listOf("ru") }
    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                val rawStore = signingProps.getProperty("storeFile")
                val resolvedStore =
                    File(rawStore).let {
                        if (it.isAbsolute) it else File(signingPropsFile.parentFile, rawStore)
                    }
                storeFile = resolvedStore
                storePassword = signingProps.getProperty("storePassword")
                keyAlias = signingProps.getProperty("keyAlias")
                keyPassword = signingProps.getProperty("keyPassword")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    buildTypes {
        getByName("debug") {
            buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:8080\"")
        }
        getByName("release") {
            if (hasReleaseSigning) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            buildConfigField(
                "String",
                "API_BASE_URL",
                "\"${providers.gradleProperty("offerApiBaseUrl").getOrElse("https://offer.mxl.wtf")}\"",
            )
        }
        // Optimized build for a physical phone; same signing key/application ID preserves installed
        // data.
        // Talks to the hosted test API by default; -PofferPhoneApiBaseUrl=http://127.0.0.1:8080 for
        // USB + adb reverse.
        create("phone") {
            initWith(getByName("release"))
            isDebuggable = false
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
            buildConfigField(
                "String",
                "API_BASE_URL",
                "\"${providers.gradleProperty("offerPhoneApiBaseUrl").getOrElse("https://offer.mxl.wtf")}\"",
            )
        }
    }
    testOptions { unitTests.isIncludeAndroidResources = true }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
}

tasks.withType<Test>().configureEach {
    maxHeapSize = "1536m"
    maxParallelForks = 1
    systemProperty("robolectric.dependency.repo.url", "https://repo.maven.apache.org/maven2")
    systemProperty("sun.net.client.defaultConnectTimeout", "15000")
    systemProperty("sun.net.client.defaultReadTimeout", "60000")
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.03.01"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    androidTestImplementation(platform("androidx.compose:compose-bom:2025.03.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    testImplementation("androidx.test:core:1.6.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
}
