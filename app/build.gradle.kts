plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.jetbrainsKotlinAndroid)
    //PER PARCELIZE-----
    id("kotlin-parcelize")
    //AGGIUNTO PLUGIN PER ROOM
    id("kotlin-kapt")
    alias(libs.plugins.googleAndroidLibrariesMapsplatformSecretsGradlePlugin)
}

android {
    namespace = "com.progetto.ecommerce"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.progetto.ecommerce"
        minSdk = 30
        targetSdk = 34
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    //AGGIUNTA DIPENDENZA PER VIEW BINDING
    buildFeatures{
        viewBinding = true
    }

    //AGGIUNTA DIPENDENZA PER DATABINDING
    dataBinding{
        enable = true
    }

}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    //DIPENDENZE VIEWMODEL------
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:lifecycle_version")
    implementation("androidx.activity:activity-ktx:activity_version")
    //--------
    //DIPENDENZA BOTTOM NAV BAR-----
    implementation("com.google.android.material:material:1.11.0")
    //-------
    //DIPENDENZA PER GSON-----
    implementation("com.google.code.gson:gson:2.10.1")
    //-------
    //PER USARE I JSON COME I CRISTIANI-----
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.2.2")
    //-------
    //DIPENDENZA PER RETROFIT-----
    implementation("com.squareup.retrofit2:retrofit:2.1.0")
    implementation("com.squareup.retrofit2:converter-gson:2.1.0")
    implementation(libs.play.services.maps)
    //-----

    //AGGIUNTA DIPENDENZA PER COOKIES
    val dagger_version = "2.51.1"
    implementation("com.google.dagger:hilt-android:$dagger_version")
    annotationProcessor ("com.google.dagger:hilt-compiler:$dagger_version")

    // For instrumentation tests

    androidTestImplementation("com.google.dagger:hilt-android-testing:$dagger_version")
    androidTestAnnotationProcessor ("com.google.dagger:hilt-compiler:$dagger_version")
    testImplementation("com.google.dagger:hilt-android-testing:$dagger_version")
    testAnnotationProcessor ("com.google.dagger:hilt-compiler:$dagger_version")


    //DIPENDENZA PER GLIDE-----
    implementation("com.github.bumptech.glide:glide:4.12.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.12.0")
    //-----
    // AGGIUNTA DIPENDENZA PER SEARCHBAR -> Libreria di supporto per l'utilizzo di componenti UI compatibili su versioni precedenti di Android
    implementation("androidx.appcompat:appcompat:1.3.0")

    // AGGIUNTA DIPENDENZA PER ROOM
    val room_version = "2.6.1"
    implementation("androidx.room:room-ktx:$room_version")
    kapt("androidx.room:room-compiler:$room_version")


    // DIPENDENZA PER VIEWMODEL NEI FRAGMENT
    val fragment_version = "1.7.1"
    implementation ("androidx.fragment:fragment-ktx:$fragment_version")
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // DIPENDENZA PER LOCALIZZAZIONE
    implementation ("com.google.android.gms:play-services-location:21.2.0")

    //DIPENDENZA PER ACCESSO A VIDEOCAMERA
    implementation("com.google.android.gms:play-services-vision:20.1.3")



    val preference_version = "1.2.1"
    implementation("androidx.preference:preference:$preference_version")
    implementation("androidx.preference:preference-ktx:$preference_version")
}