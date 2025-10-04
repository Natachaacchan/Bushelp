plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}


android {
    namespace = "com.example.helpbus2"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.helpbus2"
        minSdk = 26
        //noinspection OldTargetApi
        targetSdk = 35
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
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {

    // Dependências que já estavam corretas
    implementation("org.osmdroid:osmdroid-android:6.1.20")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material) // Mantenha esta (v1.13.0), é a mais nova
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    // Dependências de teste
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Adicione as bibliotecas que faltavam, com a sintaxe correta
    implementation("com.google.code.gson:gson:2.8.9")
    implementation("com.squareup.okhttp3:okhttp:4.9.3")

    // Você já tem essas dependências, mas para garantir, pode declará-las explicitamente
    implementation("androidx.recyclerview:recyclerview:1.3.1") // A versão mais nova das duas que você tinha
    implementation("androidx.cardview:cardview:1.0.0")
}