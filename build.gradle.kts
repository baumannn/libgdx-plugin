plugins {
    `kotlin-dsl`
}

repositories {
    mavenCentral()
    google()
    gradlePluginPortal()
}

dependencies {
    implementation(libs.plugin.kotlin.jvm)
    implementation(libs.plugin.kotlin.serialization)

    // lwjgl3
    implementation(libs.plugin.construo)

    // android
    implementation(libs.plugin.android.application)

    // ios
    implementation(libs.plugin.robovm)
}