# Paper Plugin Template

Java 21 / Paper 1.21.4 starter with API and Paper modules, BoostedYAML and standalone Google Java Format.

## Start a project

1. Rename rootProject.name in settings.gradle.kts and pluginName / pluginGroup in gradle.properties.
2. Refactor net.tnemc.plugintemplate and PluginTemplatePlugin using IntelliJ Rename. Update the main class in plugin.yml, imports, headers and README.
3. Set versions in gradle/libs.versions.toml.
4. Run ./gradlew googleJavaFormat, then ./gradlew clean build (Windows: gradlew.bat). Install the shaded Paper/build/libs/<name>-Paper-<version>.jar, not the plain JAR.

## Configuration

config.yml starts with only config.version: 1 (nested YAML). MainConfig uses that route for automatic updates. Increase the integer when changing defaults. Existing custom values and unknown keys are retained by updater settings. Access settings through configuration().yaml() or configuration().getYaml(); call configuration().save() to persist edits. reloadConfiguration() reloads from disk. Do not use Bukkit's getConfig() for this document.

## Gradle

- googleJavaFormat: format API and Paper Java sources.
- verifyGoogleJavaFormat: fail on formatting violations; wired into check.
- :Paper:shadowJar: build installable plugin.
- publishToMavenLocal: publish API and Paper artifacts locally.
- publish: publish to CodeMC with GRADLE_PROJECT_MAVEN_USERNAME and GRADLE_PROJECT_MAVEN_PASSWORD.