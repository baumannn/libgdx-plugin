import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("java-library")
    id("org.jetbrains.kotlin.jvm")
    java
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

val teavmExt = extensions.create("libgdxTeaVm", LibGdxTeaVmExtension::class.java)

dependencies {
    implementation("com.github.xpenatan.gdx-teavm:backend-web:${LibGdxVersions.GDX_TEAVM}")
}

afterEvaluate {
    tasks.register<JavaExec>("buildJavaScriptAndRun") {
        dependsOn(getTasksByName("classes", true))
        description = "Transpile bytecode to JavaScript via TeaVM"
        mainClass.set(teavmExt.mainClass)
        classpath = sourceSets["main"].runtimeClasspath
    }
}
