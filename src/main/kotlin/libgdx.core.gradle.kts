import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("java-library")
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.serialization")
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

tasks.test {
    useJUnitPlatform()
}


dependencies {
    api("com.badlogicgames.gdx:gdx:${LibGdxVersions.GDX}")
    api("io.github.libktx:ktx-app:${LibGdxVersions.KTX}")
    api("io.github.libktx:ktx-assets:${LibGdxVersions.KTX}")
    api("io.github.libktx:ktx-graphics:${LibGdxVersions.KTX}")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:${LibGdxVersions.SERIALIZATION_JSON}")

    testImplementation("org.junit.jupiter:junit-jupiter:${LibGdxVersions.JUNIT}")
    testImplementation("io.kotest:kotest-runner-junit5-jvm:${LibGdxVersions.KOTEST}")
    testImplementation("io.kotest:kotest-assertions-core:${LibGdxVersions.KOTEST}")
    testImplementation("io.mockk:mockk:${LibGdxVersions.MOCKK}")
}
