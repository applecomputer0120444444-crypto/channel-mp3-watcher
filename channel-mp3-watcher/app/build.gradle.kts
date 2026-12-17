android {
    namespace = "jp.channelmp3.watcher"
    compileSdk = 35

    defaultConfig {
        applicationId = "jp.channelmp3.watcher"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}
