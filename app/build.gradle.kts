plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.example.vehiclerentalmanagement"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.vehiclerentalmanagement"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation("com.cloudinary:cloudinary-android:2.4.0")
    // Add Firebase Storage for file uploads
    implementation("com.google.firebase:firebase-storage:20.3.0")
// Add Glide for loading images from a URL
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation(libs.constraintlayout)

    // KEEP ONLY ONE FIREBASE LINE (using the one you explicitly provided for clarity)
    implementation("com.google.firebase:firebase-firestore-ktx:24.11.0")
    // REMOVE: implementation(libs.firebase.firestore) <--- DELETE THIS LINE

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}