pluginManagement {
    repositories {
        //添加阿里云镜像
        maven {
            url = uri("https://maven.aliyun.com/repository/google")
            url = uri("https://maven.aliyun.com/repository/jcenter")
            url = uri("https://maven.aliyun.com/repository/maven")
            url = uri("https://maven.aliyun.com/repository/maven-central")
            url = uri("https://maven.aliyun.com/repository/gradle-plugin")
            url = uri("https://maven.aliyun.com/repository/google-snapshots")
            url = uri("https://maven.aliyun.com/repository/gradle-plugin-snapshots")
            url = uri("https://maven.aliyun.com/repository/google-snapshots")
        }
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "FireBaseDemoAndroid"
include(":app")
 