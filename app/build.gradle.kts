plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.abhays11.aiconnectbridge"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.abhays11.aiconnectbridge"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
    buildFeatures { compose = true }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.browser:browser:1.8.0")          // Custom Tabs
    implementation("androidx.webkit:webkit:1.12.1")           // WebViewAssetLoader
    implementation("com.android.billingclient:billing-ktx:7.1.1") // Play Billing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
