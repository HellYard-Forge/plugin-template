plugins {
    java
    `maven-publish`
    alias(libs.plugins.shadow)
}
val pluginName = providers.gradleProperty("pluginName").get()
val apiVersion = libs.versions.paperApiLevel.get()
dependencies {
    implementation(project(":API"))
    compileOnly(libs.paper.api)
}
tasks.processResources {
    val properties = mapOf("version" to project.version.toString(), "apiVersion" to apiVersion, "pluginName" to pluginName)
    inputs.properties(properties)
    filesMatching("plugin.yml") { expand(properties) }
}
tasks.jar { archiveClassifier.set("plain") }
tasks.shadowJar {
    archiveBaseName.set("$pluginName-Paper")
    archiveClassifier.set("")
    mergeServiceFiles()
}
tasks.build { dependsOn(tasks.shadowJar) }
publishing {
    publications {
        create<MavenPublication>("shadow") {
            from(components["shadow"])
            artifactId = "$pluginName-Paper"
        }
    }
    repositories {
        maven {
            name = "CodeMC"
            url = uri("https://repo.codemc.io/repository/creatorfromhell/")
            credentials {
                username = System.getenv("GRADLE_PROJECT_MAVEN_USERNAME")
                password = System.getenv("GRADLE_PROJECT_MAVEN_PASSWORD")
            }
        }
    }
}
