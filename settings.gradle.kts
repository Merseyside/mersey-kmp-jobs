@file:Suppress("UnstableApiUsage")

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        mavenLocal()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        mavenLocal()
        // Рабочий GitLab нужен только его же CI: там нет mavenLocal с каталогами версий.
        // Без плагина izibook, чтобы остальные сборки не требовали VPN
        val gitlabJobToken: String? = System.getenv("CI_JOB_TOKEN")
        if (System.getenv("CI_API_V4_URL") != null && gitlabJobToken != null) {
            maven("https://gitlab.izibook.ru/api/v4/groups/android/-/packages/maven") {
                name = "IzibookGitlab"
                credentials(HttpHeaderCredentials::class) {
                    name = "Job-Token"
                    value = gitlabJobToken
                }
                authentication {
                    create<HttpHeaderAuthentication>("header")
                }
                content {
                    includeGroupAndSubgroups("io.github.merseyside")
                    includeGroupAndSubgroups("ru.izibook")
                }
            }
        }
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        // The version catalogs are published here from ../izidesk-mobile/mersey-libs/catalog-versions
    }

    val group = "io.github.merseyside"
    val catalogVersions = "1.8.41"

    versionCatalogs {
        create("common") { from("$group:catalog-version-common:$catalogVersions") }
        create("multiplatformLibs") { from("$group:catalog-version-multiplatform:$catalogVersions") }
        create("androidLibs") { from("$group:catalog-version-android:$catalogVersions") }
        create("catalogPlugins") { from("$group:catalog-version-plugins:$catalogVersions") }
    }
}

rootProject.name = "mersey-kmp-jobs"

// Long-running jobs: the contract, the runtime and the process hold on every platform
include(":jobs-core")
