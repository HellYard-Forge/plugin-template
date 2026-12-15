plugins {
    `java-library`
    `maven-publish`
}
dependencies { api(libs.boosted.yaml) }
java { withSourcesJar() }
publishing {
    publications {
        create<MavenPublication>("api") {
            from(components["java"])
            artifactId = "${providers.gradleProperty("pluginName").get()}-API"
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
