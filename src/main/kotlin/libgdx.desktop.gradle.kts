import io.github.fourlastor.construo.Target
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("java-library")
    id("org.jetbrains.kotlin.jvm")
    application
    id("io.github.fourlastor.construo")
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

tasks.withType<JavaCompile> {
    options.isIncremental = true
}

// register the extension so consuming projects can do libgdxDesktop { }
val desktopExt = extensions.create("libgdxDesktop", LibGdxDesktopExtension::class.java)

dependencies {
    implementation("com.badlogicgames.gdx:gdx-backend-lwjgl3:${LibGdxVersions.GDX}")
    implementation("com.badlogicgames.gdx:gdx-platform:${LibGdxVersions.GDX}:natives-desktop")
}

sourceSets {
    main {
        resources.srcDirs(rootProject.file("assets"))
    }
}

construo {
    name.set(desktopExt.appName)
    humanName.set(desktopExt.appName)
    version = project.version.takeIf { it != "unspecified" } ?: "0.1.0"
    targets {
        create<Target.Linux>("linuxX64") {
            architecture.set(Target.Architecture.X86_64)
            jdkUrl.set("https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.17%2B10/OpenJDK17U-jdk_x64_linux_hotspot_17.0.17_10.tar.gz")
        }
        create<Target.MacOs>("macM1") {
            architecture.set(Target.Architecture.AARCH64)
            jdkUrl.set("https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.17%2B10/OpenJDK17U-jdk_aarch64_mac_hotspot_17.0.17_10.tar.gz")
            identifier.set("com.${desktopExt.appName}")
        }
        create<Target.MacOs>("macX64") {
            architecture.set(Target.Architecture.X86_64)
            jdkUrl.set("https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.17%2B10/OpenJDK17U-jdk_x64_mac_hotspot_17.0.17_10.tar.gz")
            identifier.set("com.${desktopExt.appName}")
        }
        create<Target.Windows>("winX64") {
            architecture.set(Target.Architecture.X86_64)
            jdkUrl.set("https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.17%2B10/OpenJDK17U-jdk_x64_windows_hotspot_17.0.17_10.zip")
        }
    }
}

// everything below runs after the consuming project's build.gradle.kts
// has been evaluated, so desktopExt.mainClass/appName are populated by then
afterEvaluate {
    application {
        mainClass.set(desktopExt.mainClass)
    }

    val os = System.getProperty("os.name").lowercase()
    tasks.named<JavaExec>("run") {
        if (os.contains("mac")) {
            jvmArgs("-XstartOnFirstThread", "-Djava.awt.headless=true")
        }
    }

    val jarName = "${project.name}-${project.version}.jar"
    tasks.named<Jar>("jar") {
        archiveFileName.set(jarName)
        destinationDirectory = file("${project.layout.buildDirectory.asFile.get().absolutePath}/lib")
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
        dependsOn(configurations.runtimeClasspath)
        from({
            configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) }
        })
        exclude("META-INF/INDEX.LIST", "META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
        manifest {
            attributes["Main-Class"] = desktopExt.mainClass
        }
        doLast {
            file(archiveFile).setExecutable(true, false)
        }
    }


    tasks.register("dist") {
        dependsOn("jar")
    }
}