plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Version published to Maven Local by the same CI job (root gradle.properties by default).
val appdimensVersion: String = providers.gradleProperty("appdimens.version").get()

android {
    namespace = "com.appdimens.consumertest"
    compileSdk = 37
    defaultConfig {
        applicationId = "com.appdimens.consumertest"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
    buildTypes {
        release {
            // Only the consumer rules shipped inside the AARs protect the library here.
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true }
}

dependencies {
    implementation(platform("io.github.bodenberg:appdimens-dynamic-bom:$appdimensVersion"))
    implementation("io.github.bodenberg:appdimens-dynamic")
    for (strategy in listOf(
        "auto", "density", "diagonal", "fill", "fit", "fluid", "interpolated", "logarithmic",
        "percent", "perimeter", "power", "resize", "units", "custom",
    )) implementation("io.github.bodenberg:appdimens-dynamic-$strategy")

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
}
