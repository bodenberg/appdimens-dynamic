// EN Standalone app that consumes the published-shape AARs (Maven Local), never project(":library-*").
// PT App isolado que consome os AARs como são publicados (Maven Local), nunca project(":library-*").
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // The AppDimens AARs may only come from Maven Local: an artifact missing there must fail the
        // build instead of silently falling back to the version on Maven Central.
        exclusiveContent {
            forRepository { mavenLocal() }
            filter { includeGroup("io.github.bodenberg") }
        }
        google()
        mavenCentral()
    }
    versionCatalogs {
        create("libs") { from(files("../gradle/libs.versions.toml")) }
    }
}

rootProject.name = "appdimens-consumer-test"
include(":app")
