plugins {
    alias(libs.plugins.vanniktech.maven.publish) apply false
}

val releaseVersion = providers.gradleProperty("releaseVersion")
    .map { it.removePrefix("v") }
    .orElse("0.1.0-SNAPSHOT")

allprojects {
    if (System.getenv("JITPACK") != null) {
        group = "com.github.damgoodsoftware.damgood-spring"
    } else {
        group = "com.damgoodsoftware.spring"
        version = releaseVersion.get()
    }

    repositories {
        mavenCentral()
    }

    tasks.withType<GenerateModuleMetadata>().configureEach {
        enabled = false
    }
}

subprojects {
    plugins.withId("java") {
        extensions.configure<JavaPluginExtension> {
            toolchain {
                languageVersion.set(JavaLanguageVersion.of(21))
            }
        }
    }

    plugins.withId("com.vanniktech.maven.publish") {
        extensions.configure<com.vanniktech.maven.publish.MavenPublishBaseExtension> {
            publishToMavenCentral(automaticRelease = true)
            if (providers.gradleProperty("signingInMemoryKey").isPresent) {
                signAllPublications()
            }
            pom {
                name.set(project.name)
                description.set("DamGood Software Spring module: ${project.name}")
                url.set("https://github.com/damgoodsoftware/damgood-spring")
                licenses {
                    license {
                        name.set("Apache License, Version 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                        distribution.set("repo")
                    }
                }
                developers {
                    developer {
                        id.set("damgoodsoftware")
                        name.set("DamGood Software")
                        url.set("https://github.com/damgoodsoftware")
                    }
                }
                scm {
                    connection.set("scm:git:git://github.com/damgoodsoftware/damgood-spring.git")
                    developerConnection.set("scm:git:ssh://git@github.com/damgoodsoftware/damgood-spring.git")
                    url.set("https://github.com/damgoodsoftware/damgood-spring")
                }
            }
        }

        plugins.withId("java-library") {
            extensions.configure<org.gradle.api.publish.PublishingExtension> {
                publications.withType<org.gradle.api.publish.maven.MavenPublication>().configureEach {
                    versionMapping {
                        usage("java-api") {
                            fromResolutionOf("runtimeClasspath")
                        }
                        usage("java-runtime") {
                            fromResolutionResult()
                        }
                    }
                }
            }
        }
    }

    tasks.withType<JavaCompile>().configureEach {
        options.release.set(21)
        options.encoding = "UTF-8"
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }
}