plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }

android { namespace = "jp.channelmp3.watcher"; compileSdk = 35
    defaultConfig { applicationId = "jp.channelmp3.watcher"; minSdk = 26; targetSdk = 35; versionCode = 1; versionName = "1.0.0" }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-ktx:1.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
