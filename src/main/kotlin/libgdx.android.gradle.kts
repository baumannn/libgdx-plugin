import com.android.build.api.dsl.ApplicationExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.*

plugins {
    id("com.android.application")
}

configurations {
    create("natives")
}

dependencies {
    add("coreLibraryDesugaring", "com.android.tools:desugar_jdk_libs:${LibGdxVersions.DESUGAR_JDK_LIBS}")
    add("implementation", "com.badlogicgames.gdx:gdx-backend-android:${LibGdxVersions.GDX}")
    add("natives", "com.badlogicgames.gdx:gdx-platform:${LibGdxVersions.GDX}:natives-arm64-v8a")
    add("natives", "com.badlogicgames.gdx:gdx-platform:${LibGdxVersions.GDX}:natives-armeabi-v7a")
    add("natives", "com.badlogicgames.gdx:gdx-platform:${LibGdxVersions.GDX}:natives-x86")
    add("natives", "com.badlogicgames.gdx:gdx-platform:${LibGdxVersions.GDX}:natives-x86_64")
}

// configure everything that doesn't depend on androidExt at evaluation time
extensions.configure<ApplicationExtension> {
    compileSdk = 36

    sourceSets {
        getByName("main") {
            manifest.srcFile("AndroidManifest.xml")
            java.directories += setOf("src/main/java", "src/main/kotlin")
            aidl.directories += setOf("src/main/java", "src/main/kotlin")
            renderscript.directories += setOf("src/main/java", "src/main/kotlin")
            res.directories += setOf("res")
            assets.directories += setOf("../assets")
            jniLibs.directories += setOf("libs")
        }
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/robovm/ios/robovm.xml", "META-INF/DEPENDENCIES.txt", "META-INF/DEPENDENCIES",
                "META-INF/dependencies.txt", "**/*.gwt.xml"
            )
            pickFirsts += setOf(
                "META-INF/LICENSE.txt", "META-INF/LICENSE", "META-INF/license.txt", "META-INF/LGPL2.1",
                "META-INF/NOTICE.txt", "META-INF/NOTICE", "META-INF/notice.txt"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }

    defaultConfig {
        minSdk = 21
        targetSdk = 36
        multiDexEnabled = true
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

extensions.configure<org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension> {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

tasks.register("copyAndroidNatives") {
    doFirst {
        file("libs/armeabi-v7a/").mkdirs()
        file("libs/arm64-v8a/").mkdirs()
        file("libs/x86_64/").mkdirs()
        file("libs/x86/").mkdirs()

        configurations["natives"].copy().files.forEach { jar ->
            val outputDir = when {
                jar.name.endsWith("natives-armeabi-v7a.jar") -> file("libs/armeabi-v7a")
                jar.name.endsWith("natives-arm64-v8a.jar") -> file("libs/arm64-v8a")
                jar.name.endsWith("natives-x86_64.jar") -> file("libs/x86_64")
                jar.name.endsWith("natives-x86.jar") -> file("libs/x86")
                else -> null
            }
            outputDir?.let {
                copy { from(zipTree(jar)); into(it); include("*.so") }
            }
        }
    }
}

tasks.matching { it.name.contains("merge") && it.name.contains("JniLibFolders") }.configureEach {
    dependsOn("copyAndroidNatives")
}

afterEvaluate {

    val appExtension = extensions.findByType<ApplicationExtension>()
    val appId = appExtension?.defaultConfig?.applicationId ?: ""

    tasks.register<Exec>("run") {
        val sdkDir = project.file("../local.properties").takeIf { it.exists() }?.let { file ->
            Properties().apply { file.inputStream().use { load(it) } }.getProperty("sdk.dir")
        } ?: System.getenv("ANDROID_SDK_ROOT")

        val adb = "$sdkDir/platform-tools/adb"
        commandLine(
            adb, "shell", "am", "start", "-n",
            "$appId/$appId.android.AndroidLauncher"
        )
    }
}