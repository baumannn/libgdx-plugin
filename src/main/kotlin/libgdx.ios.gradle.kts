import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("java-library")
    id("org.jetbrains.kotlin.jvm")
    id("robovm")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

tasks {
    withType<JavaCompile> {
        options.isIncremental = true
    }
    named<JavaCompile>("compileJava") { options.encoding = "UTF-8" }
    named<JavaCompile>("compileTestJava") { options.encoding = "UTF-8" }
}

val iosExt = extensions.create("libgdxIos", LibGdxIosExtension::class.java)

dependencies {
    implementation("com.badlogicgames.gdx:gdx-backend-robovm:${LibGdxVersions.GDX}")
    implementation("com.mobidevelop.robovm:robovm-cocoatouch:${LibGdxVersions.ROBOVM}")
    implementation("com.mobidevelop.robovm:robovm-rt:${LibGdxVersions.ROBOVM}")
    implementation("com.badlogicgames.gdx:gdx-platform:${LibGdxVersions.GDX}:natives-ios")
}

tasks.matching { it.name in listOf("launchIPhoneSimulator", "launchIPadSimulator", "launchIOSDevice", "createIPA") }
    .configureEach {
        dependsOn(tasks.build)
    }

afterEvaluate {
    extra["mainClass"] = iosExt.mainClass

    extensions.configure<org.robovm.gradle.RoboVMPluginExtension> {
        iosExt.iosSignIdentity?.let { iosSignIdentity = it }
        iosExt.iosProvisioningProfile?.let { iosProvisioningProfile = it }
        isIosSkipSigning = iosExt.isIosSkipSigning
        archs = iosExt.archs
    }
}
