plugins {
    alias(libs.plugins.allegro.tech.build.axion.release)
    alias(libs.plugins.vanniktech.maven.publish) apply false
    alias(libs.plugins.spotless)
}

scmVersion {
    tag {
        prefix.set("v") // Matches tags like v1.0.0
    }
}

val resolvedVersion: Provider<String> =
    providers
        .environmentVariable("VERSION")
        .map { it.removePrefix("v") }
        .orElse(providers.provider { scmVersion.version })

allprojects {
    version = resolvedVersion.get()

    val isJitpack = providers.environmentVariable("JITPACK").isPresent
    group =
        if (isJitpack) {
            "com.github.damgoodsoftware.damgood-spring"
        } else {
            "com.damgoodsoftware.spring"
        }

    repositories {
        mavenCentral()
    }

    tasks.withType<GenerateModuleMetadata>().configureEach {
        enabled = !isJitpack
    }
}

subprojects {
    apply(plugin = "com.diffplug.spotless")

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
            extensions.configure<PublishingExtension> {
                publications.withType<MavenPublication>().configureEach {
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

allprojects {
    val isRootProject = this == rootProject

    extensions.configure<com.diffplug.gradle.spotless.SpotlessExtension> {
        java {
            target("src/**/*.java")
            palantirJavaFormat(
                libs.versions.palantir.java.format
                    .get(),
            )
        }

        kotlinGradle {
            if (isRootProject) {
                target("build.gradle.kts", "settings.gradle.kts")
            } else {
                target("build.gradle.kts")
            }
            ktlint(libs.versions.ktlint.get())
        }
    }
}
