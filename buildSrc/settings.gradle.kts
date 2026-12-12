@file:Suppress("UnstableApiUsage")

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
        gradlePluginPortal()
    }

    val catalogVersions = "1.8.41"
    val group = "io.github.merseyside"

    versionCatalogs {
        create("catalogGradle") {
            from("$group:catalog-version-gradle:$catalogVersions")
        }
    }
}

// Явное имя: с включёнными projects без него кэш сборки зависит от имени папки
rootProject.name = "buildSrc"
