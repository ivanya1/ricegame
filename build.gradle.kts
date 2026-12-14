import com.github.jengelman.gradle.plugins.shadow.transformers.Log4j2PluginsCacheFileTransformer
plugins {
    java
    application
    id("com.gradleup.shadow") version "8.3.5"
}

group = "com.ricegame"
version = "1.0"

repositories { mavenCentral() }

java {
    toolchain { languageVersion = JavaLanguageVersion.of(27) }   // твой реальный JDK
}

// Ключевая строка для ПЕРЕНОСИМОСТИ: компилируем байткод под Java 21,
// а не под 27. Иначе на чужом компе с Java 21 будет UnsupportedClassVersionError.
tasks.withType<JavaCompile>().configureEach {
    options.release = 21
}

val jfx  = "21.0.2"   // LTS JavaFX — работает и на JDK 21, и на JDK 27 [[1]]
val plat = "win"      // linux / mac / mac-aarch64 для других ОС

dependencies {
    for (p in listOf("win", "linux", "mac", "mac-aarch64")) {
        for (m in listOf("base", "graphics", "controls", "fxml")) {
            implementation("org.openjfx:javafx-$m:$jfx:$p")
        }
    }

    implementation("org.apache.logging.log4j:log4j-api:2.23.1")
    implementation("org.apache.logging.log4j:log4j-core:2.23.1")

    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testImplementation("org.junit.platform:junit-platform-console:1.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

application {
    mainClass.set("ricegame.gui.GuiLauncher")
    applicationDefaultJvmArgs = listOf("-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8")
}

tasks.test { useJUnitPlatform() }

tasks.shadowJar {
    archiveBaseName.set("ricegame")
    archiveVersion.set("1.0")
    archiveClassifier.set("all")

    from(sourceSets.test.get().output)
    configurations = listOf(project.configurations.testRuntimeClasspath.get())

    manifest {
        attributes(
            "Main-Class" to "ricegame.gui.GuiLauncher",
            "Multi-Release" to "true"      // log4j-core — multi-release jar
        )
    }

    mergeServiceFiles()
    transform(Log4j2PluginsCacheFileTransformer::class.java)  // без этого log4j2.xml не найдёт Console/File/PatternLayout

    exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA", "module-info.class")
}