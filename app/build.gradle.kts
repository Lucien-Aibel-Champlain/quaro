plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.teamquaro.quaro"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.teamquaro.quaro"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    var camerax_version = "1.7.0"
    implementation("androidx.camera:camera-core:${camerax_version}")
    implementation("androidx.camera:camera-camera2:${camerax_version}")
    implementation("androidx.camera:camera-lifecycle:${camerax_version}")
    implementation("androidx.camera:camera-video:${camerax_version}")

    implementation("androidx.camera:camera-view:${camerax_version}")
    implementation("androidx.camera:camera-extensions:${camerax_version}")

    implementation("org.mapsforge:mapsforge-core:master-SNAPSHOT@jar")
    implementation("org.mapsforge:mapsforge-map:master-SNAPSHOT@jar")
    implementation("org.mapsforge:mapsforge-map-reader:master-SNAPSHOT@jar")
    implementation("org.mapsforge:mapsforge-themes:master-SNAPSHOT@jar")

    implementation("org.mapsforge:mapsforge-map-android:master-SNAPSHOT@jar")
    implementation("com.caverock:androidsvg:1.4")
}