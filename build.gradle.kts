// Réglage 2: org.gradle.test-retry is on the Gradle Plugin Portal only; Maven Central (tried before the portal by
// pluginManagement) rate-limits shared cloud addresses with 429, which fails the build instead of falling through.
// So the root buildscript resolves its classpath without Maven Central (the other plugins come from Google and
// the Google-hosted Maven Central copy, as in settings.gradle.kts), and app/build.gradle.kts applies it by id.
buildscript {
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        gradlePluginPortal()
    }
    dependencies {
        classpath(libs.test.retry.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.roborazzi) apply false
}
