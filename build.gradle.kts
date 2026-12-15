plugins {
    base
}

val pluginVersion = libs.versions.pluginVersion.get()
val javaVersion = libs.versions.java.get().toInt()
val formatterVersion = libs.versions.googleFormatTool.get()

allprojects {
    group = providers.gradleProperty("pluginGroup").get()
    version = pluginVersion
    repositories {
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://repo.codemc.io/repository/maven-public/")
    }
}

subprojects {
    pluginManager.withPlugin("java") {
        extensions.configure<JavaPluginExtension> {
            toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
        }
        tasks.withType<JavaCompile>().configureEach {
            options.encoding = "UTF-8"
            options.release.set(javaVersion)
        }
    }
}

val googleJavaFormatter by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
    isTransitive = false
}
dependencies {
    googleJavaFormatter("com.google.googlejavaformat:google-java-format:$formatterVersion:all-deps")
}
val javaSources = fileTree(rootDir) {
    include("API/src/**/*.java", "Paper/src/**/*.java")
    exclude("**/build/**", "**/generated/**")
}
fun formatterTask(taskName: String, taskDescription: String, vararg flags: String) =
    tasks.register<JavaExec>(taskName) {
        group = "formatting"
        description = taskDescription
        classpath = googleJavaFormatter
        mainClass.set("com.google.googlejavaformat.java.Main")
        jvmArgs(listOf("api", "code", "file", "parser", "tree", "util").map {
            "--add-exports=jdk.compiler/com.sun.tools.javac.$it=ALL-UNNAMED"
        })
        inputs.files(javaSources)
        onlyIf { !javaSources.isEmpty }
        doFirst {
            setArgs(flags.toList() + javaSources.files.sortedBy { it.path }.map { it.absolutePath })
        }
    }
val googleJavaFormat = formatterTask("googleJavaFormat", "Formats Java sources.", "--replace")
val verifyGoogleJavaFormat = formatterTask("verifyGoogleJavaFormat", "Checks Java formatting.", "--dry-run", "--set-exit-if-changed")
verifyGoogleJavaFormat.configure { mustRunAfter(googleJavaFormat) }
tasks.named("check") { dependsOn(verifyGoogleJavaFormat) }
subprojects {
    pluginManager.withPlugin("java") {
        tasks.named("check") { dependsOn(verifyGoogleJavaFormat) }
        tasks.withType<JavaCompile>().configureEach { mustRunAfter(googleJavaFormat) }
    }
}
